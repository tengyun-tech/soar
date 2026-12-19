import html2Canvas from 'html2canvas';
import JsPDF from 'jspdf';
import printJS from "print-js";

const pdf = (title: string, htmlId: string, action: 'print' | 'save') => {
    const element = document.querySelector(htmlId) as HTMLElement;
    element.style.height = element.scrollHeight + 'px';
    document.documentElement.scrollTop = 0
    document.body.scrollTop = 10
    setTimeout(() => {
        // // 以下注释的是增加导出的pdf水印
        // const value = '我是水印'
        // //创建一个画布
        // let can = document.createElement('canvas')
        // //设置画布的长宽
        // can.width = 400
        // can.height = 500

        // let cans = can.getContext('2d') as any
        // //旋转角度
        // cans.rotate((-15 * Math.PI) / 180)
        // cans.font = '18px Vedana'
        // //设置填充绘画的颜色、渐变或者模式
        // cans.fillStyle = 'rgba(200, 200, 200, 0.40)'
        // //设置文本内容的当前对齐方式
        // cans.textAlign = 'left'
        // //设置在绘制文本时使用的当前文本基线
        // cans.textBaseline = 'Middle'
        // //在画布上绘制填色的文本（输出的文本，开始绘制文本的X坐标位置，开始绘制文本的Y坐标位置）
        // cans.fillText(value, can.width / 8, can.height / 2)
        // let div = document.createElement('div')
        // div.style.pointerEvents = 'none'
        // div.style.top = '20px'
        // div.style.left = '-20px'
        // div.style.position = 'fixed'
        // div.style.zIndex = '100000'
        // div.style.width = element.scrollHeight + 'px'
        // div.style.height = element.scrollHeight + 'px'
        // div.style.background =
        //   'url(' + can.toDataURL('image/png') + ') left top repeat'
        // element.appendChild(div)

        html2Canvas(element, {
            allowTaint: true,
            useCORS: true,
            scale: 2,
            height: element.scrollHeight,
            windowHeight: element.scrollHeight,
        }).then(function (canvas) {
            var contentWidth = canvas.width
            var contentHeight = canvas.height
            // 一页pdf显示html页面生成的canvas高度;
            var pageHeight = (contentWidth * 841.89) / 592.28
            // 未生成pdf的html页面高度
            var leftHeight = contentHeight
            // 页面偏移
            var position = 0
            // a4纸的尺寸[595.28,841.89]，html页面生成的canvas在pdf中图片的宽高  //40是左右页边距
            var imgWidth = 595.28 - 80
            var imgHeight = (592.28 / contentWidth) * contentHeight

            var pageData = canvas.toDataURL('image/jpeg', 1.0)

            var pdf = new JsPDF('p', 'pt', 'a4')

            // 有两个高度需要区分，一个是html页面的实际高度，和生成pdf的页面高度(841.89)
            // 当内容未超过pdf一页显示的范围，无需分页
            if (leftHeight < pageHeight) {
                pdf.addImage(pageData, 'JPEG', 40, 20, imgWidth, imgHeight)
            } else {
                while (leftHeight > 0) {
                    pdf.addImage(pageData, 'JPEG', 40, position, imgWidth, imgHeight)
                    leftHeight -= pageHeight
                    position -= 841.89
                    // 避免添加空白页
                    if (leftHeight > 0) {
                        pdf.addPage()
                    }
                }
            }
            if (action == 'print') {
                const url = canvas.toDataURL()
                printJS({
                    printable: url,
                    type: 'image',
                    style: `@media print { @page {size: auto; margin-top: 0; } body{margin-top: 0}}`
                    //style: '@page{size:auto;margin: 0cm 0cm 0cm 0cm;}' //去除页眉页脚
                })
            }
            if (action == 'save') {
                pdf.save(title + '.pdf')
            }
        })
    }, 1000)
}

export default pdf;
