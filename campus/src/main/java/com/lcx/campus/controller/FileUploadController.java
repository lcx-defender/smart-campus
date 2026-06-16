package com.lcx.campus.controller;

import com.lcx.campus.annotation.Log;
import com.lcx.campus.constant.FileConstants;
import com.lcx.campus.domain.po.User;
import com.lcx.campus.domain.vo.Result;
import com.lcx.campus.enums.BusinessType;
import com.lcx.campus.service.IUserService;
import com.lcx.campus.utils.FileUploadUtils;
import com.lcx.campus.utils.MimeTypeUtils;
import com.lcx.campus.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器，登录用户可用，保留文件校验与操作日志。
 */
@RestController
@RequestMapping("/upload")
public class FileUploadController {

    @Resource
    private FileStorageService fileStorageService;

    @Resource
    private IUserService userService;

    /**
     * 上传通用图片。
     *
     * @param file 图片文件
     * @return 图片访问地址
     */
    @PostMapping("/image")
    @Log(title = "上传图片", businessType = BusinessType.OTHER)
    public Result uploadImage(@RequestParam("image") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("上传失败，请选择文件");
        }
        String imgUrl = FileUploadUtils.upload(FileConstants.IMAGE_UPLOAD_DIR, file, MimeTypeUtils.IMAGE_EXTENSION, fileStorageService);
        return Result.success("上传成功", imgUrl);
    }

    /**
     * 上传附件图片。
     *
     * @param file 附件图片文件
     * @return 图片访问地址
     */
    @PostMapping("/attachImg")
    @Log(title = "上传附件图片", businessType = BusinessType.OTHER)
    public Result uploadAttachment(@RequestParam("attachImg") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("上传失败，请选择文件");
        }
        String imgUrl = FileUploadUtils.upload(FileConstants.ATTACH_IMAGE_UPLOAD_DIR, file, MimeTypeUtils.IMAGE_EXTENSION, fileStorageService);
        return Result.success("上传成功", imgUrl);
    }

    /**
     * 上传当前用户头像并更新用户头像地址。
     *
     * @param file 头像文件
     * @return 头像访问地址
     */
    @PostMapping("/avatar")
    @Log(title = "上传头像", businessType = BusinessType.OTHER)
    public Result uploadAvatar(@RequestParam("avatar") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("上传失败，请选择文件");
        }
        String imgUrl = FileUploadUtils.upload(FileConstants.AVATAR_UPLOAD_DIR, file, MimeTypeUtils.IMAGE_EXTENSION, fileStorageService);
        User user = new User();
        user.setAvatar(imgUrl);
        user.setUserId(SecurityUtils.getUserId());
        boolean isSuccess = userService.updateById(user);
        return isSuccess ? Result.success("头像上传成功", imgUrl) : Result.fail("上传失败");
    }
}
