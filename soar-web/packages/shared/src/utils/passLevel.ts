export default {
    levelMap: {
        0: {name: '不合法', level: 0, desp: '密码为空'},
        1: {name: '非常弱', level: 1, desp: '密码长度大于8位且由数字、小写字母、大写字母、特殊符号等组成，至少满足1项'},
        2: {name: '弱', level: 2, desp: '密码长度大于8位且由数字、小写字母、大写字母、特殊符号等组成，至少满足2项'},
        3: {name: '一般', level: 3, desp: '密码长度大于8位且由数字、小写字母、大写字母、特殊符号等组成，至少满足3项'},
        4: {name: '强', level: 4, desp: '密码长度大于8位且由数字、小写字母、大写字母、特殊符号等组成，至少满足4项'},
        5: {name: '安全', level: 5, desp: '密码长度大于8位且由数字、小写字母、大写字母、特殊符号等组成，至少满足5项'}
    },
    levels: function () {
        return this.levelMap;
    },
    levelDesp: function (level: number) {
        //@ts-ignore
        const item = this.levelMap[level]
        if (!item) return level + ''
        return item.desp
    },
    levelName: function (level: number) {
        //@ts-ignore
        const item = this.levelMap[level]
        if (!item) return level + ''
        //@ts-ignore
        return this.levelMap[level].name
    },
    strongLevel: function (password: string) {
        if (!password) {
            return 0
        }
        let score = 0
        if (password.length >= 8) {
            score += 1
        }
        if (/\d/.test(password)) {
            score += 1
        }
        if (/[a-z]/.test(password)) {
            score += 1
        }
        if (/[A-Z]/.test(password)) {
            score += 1
        }
        if (/[!@#$%^&*]/.test(password)) {
            score += 1
        }
        return score
    }
}
