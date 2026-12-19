import dayjs from "dayjs";

export function format(date: Date | string, formatter: string = "YYYY-MM-DD HH:mm:ss") {
    if (!date) {
        return "";
    }
    return dayjs(date).format(formatter);
}
