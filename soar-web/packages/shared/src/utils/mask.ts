function normalizeText(value: string | null | undefined): string {
    return typeof value === "string" ? value.trim() : "";
}

export function maskMiddle(value: string | null | undefined, visiblePrefix: number, visibleSuffix: number, maskChar: string = "*"): string {
    const normalized = normalizeText(value);
    if (!normalized) {
        return "";
    }

    const safePrefix = Math.max(0, visiblePrefix);
    const safeSuffix = Math.max(0, visibleSuffix);
    if (normalized.length <= safePrefix + safeSuffix) {
        return normalized;
    }

    const hiddenLength = normalized.length - safePrefix - safeSuffix;
    return `${normalized.slice(0, safePrefix)}${maskChar.repeat(hiddenLength)}${normalized.slice(normalized.length - safeSuffix)}`;
}

export function maskPhoneNumber(phone: string | null | undefined): string {
    const normalized = normalizeText(phone);
    if (!normalized) {
        return "";
    }
    if (normalized.length < 7) {
        return normalized;
    }
    return maskMiddle(normalized, 3, 4);
}

export function maskEmailAddress(email: string | null | undefined): string {
    const normalized = normalizeText(email);
    if (!normalized || !normalized.includes("@")) {
        return normalized;
    }

    const [localPart, domain] = normalized.split("@");
    if (!localPart || !domain) {
        return normalized;
    }

    if (localPart.length <= 2) {
        return `${localPart[0] ?? ""}*@${domain}`;
    }

    return `${localPart[0]}${"*".repeat(localPart.length - 2)}${localPart[localPart.length - 1]}@${domain}`;
}

export function maskIdCardNumber(idCard: string | null | undefined): string {
    const normalized = normalizeText(idCard);
    if (!normalized) {
        return "";
    }
    if (normalized.length === 18) {
        return `${normalized.substring(0, 4)}**********${normalized.substring(16, 18)}`;
    }
    if (normalized.length === 15) {
        return `${normalized.substring(0, 4)}********${normalized.substring(13, 15)}`;
    }
    return "";
}
