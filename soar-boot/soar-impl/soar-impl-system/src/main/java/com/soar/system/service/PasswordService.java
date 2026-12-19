package com.soar.system.service;

import com.soar.common.model.ErrorCode;
import com.soar.core.exception.PasswordException;
import com.soar.util.StringUtils;
import com.soar.crypto.cipher.SM2Util;
import com.soar.system.domain.SysApp;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordService {
    private final ISysAppService sysAppService;

    public String decrypt(String appid, String password) {
        SysApp app = sysAppService.selectByAppid(appid);
        if (app == null) {
            throw new RuntimeException("非法的appid");
        }
        return decrypt(app, password);
    }

    /**
     * 根据APP解密数据
     *
     * @param app
     * @param encText
     * @return java.lang.String
     * @author Tengyun Tech
     * @date 2024/2/21 11:30
     */
    public String decrypt(SysApp app, String encText) throws PasswordException {
        try {
            String prikey = app.getPlatprikey();
            //2、用私钥解密
            String text = SM2Util.decrypt(prikey, encText);

            //3、拆分密码和appkey
            int index = text.lastIndexOf("|");
            String appkey = text.substring(index + 1);
            String value = text.substring(0, index);

            //4、判断appkey是否正确
            if (StringUtils.isEmpty(appkey) || !appkey.equals(app.getAppkey())) {
                throw new PasswordException(ErrorCode.ERROR_APPKEY);
            }

            return value;
        } catch (Exception e) {
            log.error("解密失败，密码：" + encText, e);
            log.debug("APP信息：" + app.toString());
            throw new PasswordException(ErrorCode.ERROR_PASSWORD_FORMAT);
        }
    }
}
