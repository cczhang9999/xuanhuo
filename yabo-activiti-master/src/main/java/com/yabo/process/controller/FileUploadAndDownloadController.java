package com.yabo.process.controller;

import com.yabo.base.controller.BaseController;
import com.yabo.configuration.ConfigurationPrestrain;
import com.yabo.constant.ResponseCodeEnum;
import com.yabo.util.ResultUtil;
import com.yabo.vo.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Api(value = "file upload and download", tags = "文件上传下载接口")
@RestController
@RequestMapping("/file")
public class FileUploadAndDownloadController extends BaseController {
    private final Logger logger = LoggerFactory.getLogger(FileUploadAndDownloadController.class);
    @Value("${netfile.path}")
    private String netFileRootPath;

    @ApiOperation(value = "单文件上传")
    @PostMapping(value = "/upload")
    public Result upload(@RequestParam("file") MultipartFile file) throws Exception {
        if (file.isEmpty()) return ResultUtil.error(ResponseCodeEnum.ERROR);
        String fileName = file.getOriginalFilename();
        String filePath = ConfigurationPrestrain.configurations.get("upload.dir") + LocalDateTime.now().toInstant(ZoneOffset.of("+8")).toEpochMilli();
        File f = new File(filePath);
        if (!f.exists()) f.mkdirs();
        File dest = new File(filePath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName);
        try {
            file.transferTo(dest);
            return ResultUtil.success(filePath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName, ResponseCodeEnum.SUCCESS);
        }
        catch (IllegalStateException e) {
            e.printStackTrace();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        return ResultUtil.error(ResponseCodeEnum.ERROR);
    }

    @ApiOperation(value = "多文件上传")
    @PostMapping(value = "/multiUpload")
    public Result multiUpload(HttpServletRequest request) throws Exception {
        List<MultipartFile> files = ((MultipartHttpServletRequest) request).getFiles("file");
        String filePath = ConfigurationPrestrain.configurations.get("upload.dir") + LocalDateTime.now().toInstant(ZoneOffset.of("+8")).toEpochMilli();
        File f = new File(filePath);
        if (!f.exists()) f.mkdirs();
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < files.size(); i++) {
            Map<String, Object> map = new HashMap<String, Object>();
            MultipartFile file = files.get(i);
            String fileName = file.getOriginalFilename();
            map.put("fileName", fileName);
            if (file.isEmpty()) {
                map.put("result", "上传文件" + fileName + "为空文件，上传失败");
                result.add(map);
                continue;
            }

            File dest = new File(filePath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName);
            try {
                logger.debug("上传文件:" + dest.toPath().toString());
                file.transferTo(dest);
                map.put("filePath", filePath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName);
            }
            catch (IOException e) {
                logger.debug("上传文件失败：" + e.getMessage() + "," + e.getCause());
                map.put("result", "上传文件" + fileName + "异常，上传失败");
            }
            result.add(map);
        }
        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "多网络文件上传")
    @PostMapping(value = "/multiNetFile")
    public Result multiNetFileUpload(HttpServletRequest request) throws Exception {
        List<MultipartFile> files = ((MultipartHttpServletRequest) request).getFiles("file");
        File f = new File(netFileRootPath);
        if (!f.exists()) {
            f.mkdirs();
        }
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (int i = 0; i < files.size(); i++) {
            Map<String, Object> map = new HashMap<String, Object>();
            MultipartFile file = files.get(i);
            String prefix = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            String fileName = UUID.randomUUID() + prefix;
            map.put("fileName", fileName);
            if (file.isEmpty()) {
                map.put("result", "上传文件" + fileName + "为空文件，上传失败");
                result.add(map);
                continue;
            }

            File dest = new File(netFileRootPath + ConfigurationPrestrain.configurations.get("upload.separator") + fileName);
            try {
                logger.debug("上传文件:" + dest.toPath().toString());
                file.transferTo(dest);
                String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                        .path(fileName)
                        .toUriString();
                map.put("filePath", fileDownloadUri);
            }
            catch (IOException e) {
                logger.debug("上传文件失败：" + e.getMessage() + "," + e.getCause());
                map.put("result", "上传文件" + fileName + "异常，上传失败");
            }
            result.add(map);
        }
        return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
    }

    @ApiOperation(value = "文件下载")
    @GetMapping(value = "/download")
    public void download(HttpServletResponse response, String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                logger.error(filePath + "文件不存在，下载文件异常");
            }
            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + URLEncoder.encode(file.getName(), "UTF-8"));
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Length", "" + file.length());
            byte[] buffer = new byte[1024];
            FileInputStream fis = null;
            BufferedInputStream bis = null;

            OutputStream os = null;//输出流

            os = response.getOutputStream();
            fis = new FileInputStream(file);
            bis = new BufferedInputStream(fis);

            int i = 0;
            while ((i = bis.read(buffer)) != -1) {
                os.write(buffer, 0, i);
            }
            os.flush();
            bis.close();
            fis.close();
            os.close();
        }
        catch (Exception e) {
            logger.error("下载文件异常");
            logger.error(e.getMessage());
        }
    }
    /**
	 * 图片转化成base64字符串,返回的string可以直接在src上显示
	 * @param file   图片文件
	 * @param fileType  图片格式
	 * @return
	 * @throws IOException
	 */
	public static String getImageStr(File file) throws IOException {
	    String fileContentBase64 = null;
	    String base64Str = "data:image/png;base64,";
	    String content = null;
	    //将图片文件转化为字节数组字符串，并对其进行Base64编码处理
	    InputStream in = null;
	    byte[] data = null;
	    //读取图片字节数组
	    try {
	        in = new FileInputStream(file);
	        data = new byte[in.available()];
	        in.read(data);
	        in.close();
	        //对字节数组Base64编码
	        if (data == null || data.length == 0) {
	            return null;
	        }
	        content = Base64.getEncoder().encodeToString(data);
	        if (content == null || "".equals(content)) {
	            return null;
	        }
	        fileContentBase64 = base64Str + content;
	    } catch (IOException e) {
	        e.printStackTrace();
	    } finally {
	        if (in != null) {
	            in.close();
	        }
	    }
	    return fileContentBase64;
	}
	
	/**
	 * 
	 * @param file
	 * @return
	 * @throws IOException
	 */
        @ApiOperation(value = "图片上传转换")
        @PostMapping(value = "/uploadBase")
		public  Result getImageStrBase(HttpServletRequest request,@RequestParam("file") MultipartFile file) throws IOException {
		    String fileContentBase64 = null;
		    String base64Str = "data:image/png;base64,";
		    String content = null;
		    List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
		    //读取图片字节数组
		    try {
		    	String fileName = file.getOriginalFilename();
		    	String mimeType=request.getServletContext().getMimeType(fileName);
		    	if(!mimeType.startsWith("image/")) {
		    		return ResultUtil.error(ResponseCodeEnum.FILE_IMAGE);
		    	}
		    	byte[] data = null;
				data=file.getBytes();
		        //对字节数组Base64编码
		        if (data == null || data.length == 0) {
		        	return ResultUtil.error( ResponseCodeEnum.FILE_NULL);
		        }
		        content = Base64.getEncoder().encodeToString(data);
		        if (content == null || "".equals(content)) {
		        	return ResultUtil.error(ResponseCodeEnum.FILE_NULL);
		        }
		        fileContentBase64 = base64Str + content;
		        Map<String, Object> map = new HashMap<String, Object>();
			    map.put("filePath", fileContentBase64);
			    map.put("fileName", fileName);
			    result.add(map);
		    } catch (Exception e) {
		        e.printStackTrace();
		    }
		    return ResultUtil.success(result, ResponseCodeEnum.SUCCESS);
		}
        
}
