package com.delta.rent.service;

import com.delta.rent.common.BusinessException;
import com.delta.rent.entity.AttachmentEntity;
import com.delta.rent.mapper.AttachmentMapper;
import com.delta.rent.vo.UploadVO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 文件上传服务。
 *
 * <p>本地文件存储模拟 OSS：文件保存到 app.upload-dir，数据库只存访问 URL。
 * 后续接入阿里云 OSS 时，只需要替换本类实现即可。</p>
 */
@Service
public class FileService {

    /** 允许上传的图片扩展名 */
    private static final String[] IMAGE_EXT = {"jpg", "jpeg", "png", "webp", "gif"};

    /** 允许上传的视频扩展名 */
    private static final String[] VIDEO_EXT = {"mp4", "webm", "mov"};

    /** 上传根目录 */
    @Value("${app.upload-dir}")
    private String uploadDir;

    /** 后端访问地址 */
    @Value("${app.base-url}")
    private String baseUrl;

    /** 附件 Mapper */
    @Resource
    private AttachmentMapper attachmentMapper;

    /**
     * 上传文件。
     *
     * @param file   文件
     * @param userId 上传人 ID
     * @return 上传结果
     */
    public UploadVO upload(MultipartFile file, Long userId) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择文件");
        }
        if (file.getSize() > 50L * 1024L * 1024L) {
            throw new BusinessException("文件不能超过 50MB");
        }
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.length() == 0) {
            originalName = "file";
        }
        String ext = extensionOf(originalName);
        boolean image = matchExt(ext, IMAGE_EXT);
        boolean video = matchExt(ext, VIDEO_EXT);
        if (!image && !video) {
            throw new BusinessException("仅支持 jpg/png/webp/gif/mp4/webm/mov 文件");
        }
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        File dir = new File(uploadDir, datePath);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException("创建上传目录失败");
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
        File target = new File(dir, fileName);
        try {
            file.transferTo(target);
        } catch (Exception e) {
            throw new BusinessException("文件保存失败");
        }
        String url = baseUrl + "/uploads/" + datePath + "/" + fileName;
        AttachmentEntity attachment = new AttachmentEntity();
        attachment.setBizType("TEMP");
        attachment.setFileName(originalName);
        attachment.setFileUrl(url);
        attachment.setFileType(image ? "IMAGE" : "VIDEO");
        attachment.setFileSize(file.getSize());
        attachment.setUploaderId(userId);
        attachmentMapper.insert(attachment);

        UploadVO vo = new UploadVO();
        vo.setUrl(url);
        vo.setFileName(originalName);
        vo.setFileType(attachment.getFileType());
        vo.setFileSize(file.getSize());
        return vo;
    }

    /**
     * 获取文件扩展名。
     *
     * @param name 文件名
     * @return 小写扩展名
     */
    private String extensionOf(String name) {
        int index = name.lastIndexOf('.');
        if (index < 0 || index == name.length() - 1) {
            return "";
        }
        return name.substring(index + 1).toLowerCase();
    }

    /**
     * 判断扩展名是否在允许列表中。
     *
     * @param ext   扩展名
     * @param allow 允许列表
     * @return true 允许
     */
    private boolean matchExt(String ext, String[] allow) {
        for (String item : allow) {
            if (item.equals(ext)) {
                return true;
            }
        }
        return false;
    }
}
