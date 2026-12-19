export function toInt(value: string | number) {
    if (typeof value === "undefined" || value == null) {
        return null;
    }
    if (typeof value === "string") {
        return parseInt(value);
    }
    return value;
}
