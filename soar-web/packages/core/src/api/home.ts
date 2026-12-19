import {getNewest} from "./news";
import {getNoticeList} from "./notice";

export function getHomeNews(limit: number) {
    return getNewest(limit);
}

export function getHomeNotices(limit: number) {
    return getNoticeList({
        pageNum: 1,
        pageSize: limit,
        type: "",
        title: "",
    });
}
