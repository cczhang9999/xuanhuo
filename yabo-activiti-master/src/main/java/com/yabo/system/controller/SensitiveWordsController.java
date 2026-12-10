package com.yabo.system.controller;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.codec.Base64Encoder;

import com.yabo.base.controller.BaseController;

import com.yabo.constant.ResponseCodeEnum;


import com.yabo.process.listener.onlineCmdb.buy.SyncCMDBListener;

import com.yabo.system.entity.*;
import com.yabo.system.service.*;
import com.yabo.util.DateFormateUtil;

import com.yabo.util.RSAUtils;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import javax.persistence.criteria.Predicate;
import java.util.*;


@Api(value = "sensitive words API", tags = "敏感词")
@RestController
@RequestMapping("/sensitiveWords")
public class SensitiveWordsController extends BaseController {
    @Autowired
    private SensitiveWordsService sensitiveWordsService;

    private Logger logger = LoggerFactory.getLogger(SyncCMDBListener.class);

    @ApiOperation(value = "敏感词列表接口")
    @RequestMapping(value = "/pageList", method = RequestMethod.GET)
    public Result getPageList(@PageableDefault(sort = {"id"}, size = 10, direction = Direction.ASC) Pageable pageable) throws Exception {
        Specification<SensitiveWordsEntity> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            return criteriaBuilder.and(predicates.toArray(new Predicate[predicates.size()]));
        };
        Page<SensitiveWordsEntity> page = sensitiveWordsService.findAll(spec, pageable);

        return ResultUtil.success(page, ResponseCodeEnum.SUCCESS);
    }
    @ApiOperation(value = "添加敏感词接口")
    @RequestMapping(value = "/addWords", method = RequestMethod.POST)
    public Result addWords(SensitiveWordsEntity sensitiveWordEntry) throws Exception {
        String sensitiveWord = sensitiveWordEntry.getSensitiveWord();
        if(sensitiveWord == null || StringUtils.isEmpty(sensitiveWord)) {
            return ResultUtil.error(ResponseCodeEnum.SENSITIVE_WORDS_NOT_NULL);
        }
        String replaceWord = sensitiveWordEntry.getReplaceWord();
        if(replaceWord == null || StringUtils.isEmpty(replaceWord)) {
            return ResultUtil.error(ResponseCodeEnum.REPLACE_WORDS_NOT_NULL);
        }
        RSAUtils.KeyStore keys = RSAUtils.createKeys();
        byte[] privateKey = RSAUtils.getPrivateKey(keys);
        byte[] sensitiveWordByte = RSAUtils.encryptByPrivateKey(sensitiveWord.getBytes(), privateKey);
        String encodeSensitiveWord =  Base64Encoder.encode(sensitiveWordByte);

        byte[] replaceWordByte = RSAUtils.encryptByPrivateKey(replaceWord.getBytes(), privateKey);
        String encodeReplaceWord =  Base64Encoder.encode(replaceWordByte);

        //查询数据库是否存在敏感词
        SensitiveWordsEntity sensitiveWords = sensitiveWordsService.findBySensitiveWord(encodeSensitiveWord);
        if(sensitiveWords != null){
            return ResultUtil.error(ResponseCodeEnum.SENSITIVE_WORDS_EXISTS);
        }

        Optional<UserEntity> user = getUser();
        sensitiveWordEntry.setCreateTime(DateFormateUtil.getTime());
        sensitiveWordEntry.setCreateUser(user.get().getName());
        sensitiveWordEntry.setSensitiveWord(encodeSensitiveWord);
        sensitiveWordEntry.setReplaceWord(encodeReplaceWord);

        sensitiveWordsService.save(sensitiveWordEntry);

        return ResultUtil.success(ResponseCodeEnum.SAVE_SUCCESS);
    }

    @ApiOperation(value = "敏感词修改接口")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    public Result update(SensitiveWordsEntity sensitiveWordEntry) throws Exception {

        String sensitiveWord = sensitiveWordEntry.getSensitiveWord();
//        if(sensitiveWord == null || StringUtils.isEmpty(sensitiveWord)) {
//            return ResultUtil.error(ResponseCodeEnum.SENSITIVE_WORDS_NOT_NULL);
//        }
        String replaceWord = sensitiveWordEntry.getReplaceWord();
//        if(replaceWord == null || StringUtils.isEmpty(replaceWord)) {
//            return ResultUtil.error(ResponseCodeEnum.REPLACE_WORDS_NOT_NULL);
//        }



        SensitiveWordsEntity sensitiveWords2 = sensitiveWordsService.findById(sensitiveWordEntry.getId());
        if(sensitiveWords2 == null){
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }



        RSAUtils.KeyStore keys = RSAUtils.createKeys();
        byte[] privateKey = RSAUtils.getPrivateKey(keys);
        if( StringUtils.isNotEmpty(sensitiveWord)) {
            byte[] sensitiveWordByte = RSAUtils.encryptByPrivateKey(sensitiveWord.getBytes(), privateKey);
            String encodeSensitiveWord =  Base64Encoder.encode(sensitiveWordByte);
            //查询数据库是否存在敏感词
            SensitiveWordsEntity sensitiveWords = sensitiveWordsService.findBySensitiveWord(encodeSensitiveWord);
            if(sensitiveWords != null && sensitiveWords.getId() != sensitiveWords2.getId()){
                return ResultUtil.error(ResponseCodeEnum.SENSITIVE_WORDS_EXISTS);
            }
            sensitiveWords2.setSensitiveWord(encodeSensitiveWord);
        }

        if( StringUtils.isNotEmpty(replaceWord)) {
            byte[] replaceWordByte = RSAUtils.encryptByPrivateKey(replaceWord.getBytes(), privateKey);
            String encodeReplaceWord =  Base64Encoder.encode(replaceWordByte);
            sensitiveWords2.setReplaceWord(encodeReplaceWord);
        }




        Optional<UserEntity> user = getUser();
        sensitiveWords2.setUpdateTime(DateFormateUtil.getTime());
        sensitiveWords2.setUpdateUser(user.get().getName());
//        sensitiveWords2.setSensitiveWord(encodeSensitiveWord);
//        sensitiveWords2.setReplaceWord(encodeReplaceWord);
        sensitiveWords2.setRemark(sensitiveWordEntry.getRemark());
        sensitiveWordsService.update(sensitiveWords2);
        return ResultUtil.success(ResponseCodeEnum.UPDATE_SUCCESS);
    }

    @ApiOperation(value = "敏感词详情/解密接口")
    @RequestMapping(value = "/details", method = RequestMethod.POST)
    public Result details(String id,String key) throws Exception {

        if(id == null || StringUtils.isEmpty(id)) {
            return ResultUtil.error(ResponseCodeEnum.ILLEGAL_PARAMETERS);
        }

        String encodeSensitiveWord = "";
        String encodeReplaceWord = "";

        SensitiveWordsEntity sensitiveWordEntry = sensitiveWordsService.findById(id);
        key = key.replaceAll(" ","+");
        if(StringUtils.isNoneEmpty(key) && sensitiveWordEntry != null) {//解密
            RSAUtils.KeyStore keys = RSAUtils.createKeys();
            byte[] publicKey = RSAUtils.getPublicKey(keys);
            if(StringUtils.equals(Base64Encoder.encode(publicKey),key)){
                byte[] sensitiveWord = Base64Decoder.decode(sensitiveWordEntry.getSensitiveWord());
                byte[] sensitiveWordByte = RSAUtils.decryptByPublicKey(sensitiveWord, publicKey);
                encodeSensitiveWord =  new String(sensitiveWordByte);

                byte[] replaceWord = Base64Decoder.decode(sensitiveWordEntry.getReplaceWord());
                byte[] replaceWordByte = RSAUtils.decryptByPublicKey(replaceWord, publicKey);
                encodeReplaceWord =  new String(replaceWordByte);
            } else {
                return ResultUtil.error(ResponseCodeEnum.KEY_NOT_MATCH);
            }

        }
        if(encodeSensitiveWord != ""){
            sensitiveWordEntry.setSensitiveWord(encodeSensitiveWord);
            sensitiveWordEntry.setReplaceWord(encodeReplaceWord);
        }


        return ResultUtil.success(sensitiveWordEntry,ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "敏感词删除接口")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.DELETE)
    public Result delete(@PathVariable(required = true) String id){

        SensitiveWordsEntity sensitiveWordEntry = sensitiveWordsService.findById(id);

        if(sensitiveWordEntry == null){
            return ResultUtil.error(ResponseCodeEnum.NOT_FIND_CONFIG);
        }
        sensitiveWordsService.delete(sensitiveWordEntry);

        return ResultUtil.success(ResponseCodeEnum.DELETE_SUCCESS);
    }


}
