const MOBILE_USER_AGENT_PATTERN =
    /(phone|pad|pod|iPhone|iPod|ios|iPad|Android|Mobile|BlackBerry|IEMobile|MQQBrowser|JUC|Fennec|wOSBrowser|BrowserNG|WebOS|Symbian|Windows Phone)/i;

export function isMobile() {
    return navigator.userAgent.match(MOBILE_USER_AGENT_PATTERN);
}
