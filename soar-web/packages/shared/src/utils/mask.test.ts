import { describe, expect, it } from "vitest";

import { maskEmailAddress, maskIdCardNumber, maskMiddle, maskPhoneNumber } from "./mask";

describe("mask helpers", () => {
    it("masks generic middle sections", () => {
        expect(maskMiddle("framework", 2, 2)).toBe("fr*****rk");
        expect(maskMiddle("ab", 2, 2)).toBe("ab");
        expect(maskMiddle("", 2, 2)).toBe("");
    });

    it("masks phone numbers and email addresses", () => {
        expect(maskPhoneNumber("13812345678")).toBe("138****5678");
        expect(maskPhoneNumber("12345")).toBe("12345");
        expect(maskEmailAddress("coder@example.com")).toBe("c***r@example.com");
        expect(maskEmailAddress("ab@example.com")).toBe("a*@example.com");
    });

    it("masks id card numbers while preserving historical compatibility", () => {
        expect(maskIdCardNumber("110101199901011234")).toBe("1101**********34");
        expect(maskIdCardNumber("110101990101123")).toBe("1101********23");
        expect(maskIdCardNumber("short")).toBe("");
    });
});
