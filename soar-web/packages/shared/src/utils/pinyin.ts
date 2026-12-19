import pinyin4js from "pinyin4js";

export function convertToPinyinString(text: string, separator = "") {
    return pinyin4js.convertToPinyinString(
        text,
        separator,
        pinyin4js.WITHOUT_TONE
    );
}
export function getShortPinyin(text: string) {
    return pinyin4js.getShortPinyin(text);
}
