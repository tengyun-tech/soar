import {h} from 'vue';
const ExpandDom = {
  functional: true,
  props: {
    row: Object,
    render: Function,
    index: Number,
    column: {
      type: Object,
      default: null
    }
  },
  render: (context:any) => {
    //详细使用方法见 https://cn.vuejs.org/v2/guide/render-function.html#createElement-%E5%8F%82%E6%95%B0
    const params = {
      row: context.row,
      index: context.index,
      column: ''
    };
    if (context.column) {
      params.column = context.column;
    }
    return context.render(h, params);
  }
}
export default ExpandDom;
