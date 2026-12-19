import dayjs from "dayjs";

import { maskIdCardNumber } from "./mask";

/**
 * 提取身份证出生年月日
 * @param iden
 * @param formatter
 */
export function format(iden: string, formatter: string = "YYYY-MM-DD HH:mm:ss") {
    const val = iden.length;
    let year;
    let month;
    let day;
    let birthday;
    if (val === 18) {
        year = iden.substring(6, 10);
        month = iden.substring(10, 12);
        day = iden.substring(12, 14);
        birthday = year + month + day;
    }
    if (val === 15) {
        year = "19" + iden.substring(6, 8);
        month = iden.substring(8, 10);
        day = iden.substring(10, 12);
        birthday = year + month + day;
    }
    return dayjs(birthday).format(formatter);
}

/**
 * 计算年龄
 * @param iden
 */
export function getAge(iden: any) {
    const val = iden.length;
    const myDate = new Date();
    const month = myDate.getMonth() + 1;
    const day = myDate.getDate();
    let age = 0;

    if (val === 18) {
        age = myDate.getFullYear() - iden.substring(6, 10) - 1;

        if (iden.substring(10, 12) < month || iden.substring(10, 12) == month && iden.substring(12, 14) <= day) age++;

    }
    if (val === 15) {
        age = myDate.getFullYear() - iden.substring(6, 8) - 1901;

        if (iden.substring(8, 10) < month || iden.substring(8, 10) == month && iden.substring(10, 12) <= day) age++;
    }
    return age;
}

/**
 * 身份证号码脱敏
 * @param iden
 */
export function maskIdCard(iden: any) {
    return maskIdCardNumber(iden);
}

/**
 * 性别代码转换
 * @param type
 */
export function getSex(type: string) {
    if (type == null) {
        type = "不明";
    } else if (type == "1") {
        type = "男";
    } else if (type == "2") {
        type = "女";
    }
    return type;
}

/**
 * 判断身份证号码是否有效
 * @param id
 */
export function isValid(id: string) {
    if (id.length !== 18) {
        return false;
    }

    // 正则表达式验证身份证前17位是否为数字，最后一位可以为数字或X
    const reg = /^[1-9]\d{5}(18|19|20)\d{2}((0[1-9])|(10|11|12))(([0-2][1-9])|10|20|30|31)\d{3}([0-9]|X)$/;
    if (!reg.test(id)) {
        return false;
    }

    // 校验最后一位校验码
    const factor = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]; // 权重因子
    const parity = [1, 0, "X", 9, 8, 7, 6, 5, 4, 3, 2]; // 校验码对应值
    let sum = 0;
    let index;
    for (let i = 0; i < id.length - 1; i++) {
        index = parseInt(id[i]);
        sum += index * factor[i];
    }
    return parity[sum % 11].toString() === id[17].toUpperCase();
}
