package com.yabo.util;

import lombok.SneakyThrows;
import org.gitlab4j.api.GitLabApi;
import org.gitlab4j.api.models.Project;
import org.gitlab4j.api.models.TreeItem;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GitlabUtil {

    // 读取工程仓库的所有文件列表
    @SneakyThrows
    public static List<String> getAllFiles(GitLabApi gitLabApi,final Long projectId, final String directory, final String branch) {
        List<String> fileNames = new ArrayList<>();
        gitLabApi.getRepositoryApi().getTree(projectId, directory, branch).forEach(file -> {
            // 如果当前是目录，则继续获取其下的文件列表
            if (file.getType().equals(TreeItem.Type.TREE)) {
                fileNames.addAll(getAllFiles(gitLabApi,projectId, file.getPath(), branch));
                return;
            }
            // 如果是文件类型，直接添加
            final String filePath = String.join("/",directory, file.getName());
            fileNames.add(filePath);

        });
        return fileNames;
    }

    // 读取工程仓库的所有文件列表
    @SneakyThrows
    public static List<Map<String,String>> getTreeList(GitLabApi gitLabApi,final Long projectId, final String directory, final String branch) {
        List<Map<String,String>> fileNames = new ArrayList<>();
        gitLabApi.getRepositoryApi().getTree(projectId, directory, branch).forEach(file -> {

            Map<String,String> fileMap = new HashMap<>();
            fileMap.put("name",file.getName());
            fileMap.put("path","test");
            fileMap.put("type",file.getType().toString());


            fileNames.add(fileMap);

            // 如果当前是目录，则继续获取其下的文件列表
            if (file.getType().equals(TreeItem.Type.TREE)) {
//                fileNames.addAll(getAllFiles(gitLabApi,projectId, file.getPath(), branch));
                return;
            }
            // 如果是文件类型，直接添加
            final String filePath = String.join("/",directory, file.getName());
//            fileNames.add(filePath);

        });
        return fileNames;
    }
}