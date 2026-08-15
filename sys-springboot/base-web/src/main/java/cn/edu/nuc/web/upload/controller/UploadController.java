package cn.edu.nuc.web.upload.controller;

import cn.edu.nuc.utils.ResultUtils;
import cn.edu.nuc.utils.ResultVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${file.upload-dir}")
    private String uploadDir;

    @PostMapping("/uploadImage")
    public ResultVo uploadImage(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResultUtils.error("上传文件不能为空");
        }
        try {
            // 按日期分目录，避免文件全堆在一个文件夹
            String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
            // 取原文件的扩展名
            String originalName = file.getOriginalFilename();
            String ext = (originalName != null && originalName.contains("."))
                    ? originalName.substring(originalName.lastIndexOf("."))
                    : "";
            // 随机文件名，防止重名覆盖
            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;

            File dir = new File(uploadDir, datePath);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File dest = new File(dir, fileName);
            file.transferTo(dest.getAbsoluteFile());

            // 返回给前端的访问地址
            String url = "/images/" + datePath + "/" + fileName;
            return ResultUtils.success("上传成功", url);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultUtils.error("上传失败");
        }
    }
}