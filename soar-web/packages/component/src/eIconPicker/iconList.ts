import {isArray, isString} from "@soar/shared/utils/type";

const add = function (list:any[], item:any) {
    let arr:any = [];
    if (item && isArray(item)) {
        arr = list.concat(item);
    } else if (item && isString(item)) {
        arr = arr.concat(list);
        arr.push(item);
    }
    return arr;
};

const remove = function (list: any[], item: string | any[]) {
    if (item && isArray(item)) {
        for (let i = 0; i < item.length; i++) {
            for (let j = 0; j < list.length; j++) {
                if (list[j] === item[i]) {
                    list.splice(j, 1);
                    j--;
                }
            }
        }
    } else if (item && isString(item)) {
        list = list.filter(function (i) {
            return i !== item;
        })
    }
    return list;
};

const iconList = {
    list: [],
    /**
     * 全局添加图标
     * @param item
     */
    addIcon: function (item: any) {
        this.list = add(this.list, item);
    },
    /**
     * 全局删除
     * @param item
     */
    removeIcon: function (item: string | any[]) {
        // @ts-ignore
        this.list = remove(this.list, item);
    }
};

export default iconList
