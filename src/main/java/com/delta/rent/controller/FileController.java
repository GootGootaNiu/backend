package com.delta.rent.controller;

import com.delta.rent.common.Result;
import com.delta.rent.common.UserContext;
import com.delta.rent.service.FileService;
import com.delta.rent.vo.UploadVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * 文件上传接口（本地存储模拟 OSS）。
 */
@Api(tags = "07-文件上传")
@RestController
@RequestMapping("/api/files")
public class FileController {

    /** 文件服务 */
    @Resource
    private FileService fileService;

    /**
     * 上传图片或视频。
     *
     * @param file 文件
     * @return 上传结果
     */
    @ApiOperation("上传文件")
    @PostMapping("/upload")
    public Result<UploadVO> upload(@RequestParam("file") MultipartFile file) {
        return Result.ok(fileService.upload(file, UserContext.requireUserId()));
    }
}
