package com.soar.system.service;

import com.soar.util.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExportService {
    private final ISysMsgService sysMsgService;

    public String run(Long receiver, ExportRunner runnable) {
        String uuid = StringUtils.genUUID();
        Thread thread = new Thread(() -> {
            String fileName = runnable.run();
            //发送通知
            String msg = "导出成功，点击下载文件<a href='javascript:void(0)' onClick='window.download(\""+fileName+"\")'>"+fileName+"</a>";
            sysMsgService.sendDownloadMsg(uuid, receiver, msg);
        });
        thread.start();
        return uuid;
    }

    public interface ExportRunner {
        String run();
    }
}
