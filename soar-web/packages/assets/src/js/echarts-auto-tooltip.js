(function (global) {
    global.echartsAutoToolTip = global.echartsAutoToolTip || {};

    /**
     *  echarts tooltip 鑷姩杞挱
     *  @author liuyishi
     *  @param chart
     *  @param chartOption
     *  @param options
     *  {
     *  interval    杞挱鏃堕棿闂撮殧锛屽崟浣嶆绉掞紝榛樿涓�2000
     *  loopSeries  boolean绫诲瀷锛岄粯璁や负false銆�
     *              true琛ㄧず寰幆鎵€鏈塻eries鐨則ooltip锛宖alse鍒欐樉绀烘寚瀹歴eriesIndex鐨則ooltip
     * 	seriesIndex 榛樿涓�0锛屾寚瀹氭煇涓郴鍒楋紙option涓殑series绱㈠紩锛夊惊鐜樉绀簍ooltip锛�
     * 	            褰搇oopSeries涓簍rue鏃讹紝浠巗eriesIndex绯诲垪寮€濮嬫墽琛�.
     *  }
     * @returns {{clearLoop: clearLoop}}
     */

    echartsAutoToolTip.loopShowTooltip = function (chart, chartOption, options) {
        var defaultOptions = {
            interval: 2000,
            loopSeries: false,
            seriesIndex: 0,
            updateData: null
        };

        if (!chart || !chartOption) {
            return {};
        }

        var dataIndex = 0; // 鏁版嵁绱㈠紩锛屽垵濮嬪寲涓�-1锛屾槸涓轰簡鍒ゆ柇鏄惁鏄涓€娆℃墽琛�
        var seriesIndex = 0; // 绯诲垪绱㈠紩
        var timeTicket = 0;
        var seriesLen = chartOption.series.length; // 绯诲垪涓暟
        var dataLen = 0; // 鏌愪釜绯诲垪鏁版嵁涓暟
        var chartType; // 绯诲垪绫诲瀷
        var first = true;

        // 涓嶅惊鐜痵eries鏃秙eriesIndex鎸囧畾鏄剧ずtooltip鐨勭郴鍒楋紝涓嶆寚瀹氶粯璁や负0锛屾寚瀹氬涓垯榛樿涓虹涓€涓�
        // 寰幆series鏃秙eriesIndex鎸囧畾寰幆鐨剆eries锛屼笉鎸囧畾鍒欎粠0寮€濮嬪惊鐜墍鏈塻eries锛屾寚瀹氬崟涓垯鐩稿綋浜庝笉寰幆锛屾寚瀹氬涓�
        // 瑕佷笉瑕佹坊鍔犲紑濮媠eries绱㈠紩鍜屽紑濮嬬殑data绱㈠紩锛�

        if (options) {
            options.interval = options.interval || defaultOptions.interval;
            options.loopSeries = options.loopSeries || defaultOptions.loopSeries;
            options.seriesIndex = options.seriesIndex || defaultOptions.seriesIndex;
            options.updateData = options.updateData || defaultOptions.updateData;
        } else {
            options = defaultOptions;
        }

        // 濡傛灉璁剧疆鐨剆eriesIndex鏃犳晥锛屽垯榛樿涓�0
        if (options.seriesIndex < 0 || options.seriesIndex >= seriesLen) {
            seriesIndex = 0;
        } else {
            seriesIndex = options.seriesIndex;
        }

        function autoShowTip() {
            function showTip() {
                // 鍒ゆ柇鏄惁鏇存柊鏁版嵁
                if (dataIndex === 0 && !first && typeof options.updateData === "function") {
                    options.updateData();
                    chart.setOption(chartOption);
                }

                var series = chartOption.series;
                chartType = series[seriesIndex].type; // 绯诲垪绫诲瀷
                dataLen = series[seriesIndex].data.length; // 鏌愪釜绯诲垪鐨勬暟鎹釜鏁�

                var tipParams = {seriesIndex: seriesIndex};
                switch (chartType) {
                    case 'map':
                    case 'pie':
                    case 'chord':
                        tipParams.name = series[seriesIndex].data[dataIndex].name;
                        break;
                    case 'radar': // 闆疯揪鍥�
                        tipParams.seriesIndex = seriesIndex;
                        tipParams.dataIndex = dataIndex;
                        break;
                    default:
                        tipParams.dataIndex = dataIndex;
                        break;
                }

                if (chartType === 'pie' || chartType === 'radar') {
                    // 鍙栨秷涔嬪墠楂樹寒鐨勫浘褰�
                    chart.dispatchAction({
                        type: 'downplay',
                        seriesIndex: options.loopSeries ? (seriesIndex === 0 ? seriesLen - 1 : seriesIndex - 1) : seriesIndex,
                        dataIndex: dataIndex === 0 ? dataLen - 1 : dataIndex - 1
                    });

                    // 楂樹寒褰撳墠鍥惧舰
                    chart.dispatchAction({
                        type: 'highlight',
                        seriesIndex: seriesIndex,
                        dataIndex: dataIndex
                    });
                }

                // 鏄剧ず tooltip
                tipParams.type = 'showTip';
                chart.dispatchAction(tipParams);

                dataIndex = (dataIndex + 1) % dataLen;
                if (options.loopSeries && dataIndex === 0 && !first) { // 鏁版嵁绱㈠紩褰�0琛ㄧず褰撳墠绯诲垪鏁版嵁宸茬粡寰幆瀹�
                    seriesIndex = (seriesIndex + 1) % seriesLen;
                }

                first = false;
            }

            showTip();
            timeTicket = setInterval(showTip, options.interval);
        }

        // 鍏抽棴杞挱
        function stopAutoShow() {
            if (timeTicket) {
                clearInterval(timeTicket);
                timeTicket = 0;

                if (chartType === 'pie' || chartType === 'radar') {
                    // 鍙栨秷楂樹寒鐨勫浘褰�
                    chart.dispatchAction({
                        type: 'downplay',
                        seriesIndex: options.loopSeries ? (seriesIndex === 0 ? seriesLen - 1 : seriesIndex - 1) : seriesIndex,
                        dataIndex: dataIndex === 0 ? dataLen - 1 : dataIndex - 1
                    });
                }
            }
        }

        var zRender = chart.getZr();

        function zRenderMouseMove(param) {
            if (param.event) {
                // 闃绘canvas涓婄殑榧犳爣绉诲姩浜嬩欢鍐掓场
                param.event.cancelBubble = true;
            }

            stopAutoShow();
        }

        // 绂诲紑echarts鍥炬椂鎭㈠鑷姩杞挱
        function zRenderGlobalOut() {
            if (!timeTicket) {
                autoShowTip();
            }
        }

        // 榧犳爣鍦╡charts鍥句笂鏃跺仠姝㈣疆鎾�
        chart.on('mousemove', stopAutoShow);
        zRender.on('mousemove', zRenderMouseMove);
        zRender.on('globalout', zRenderGlobalOut);

        autoShowTip();

        return {
            clearLoop: function () {
                if (timeTicket) {
                    clearInterval(timeTicket);
                    timeTicket = 0;
                }

                chart.off('mousemove', stopAutoShow);
                zRender.off('mousemove', zRenderMouseMove);
                zRender.off('globalout', zRenderGlobalOut);
            }
        };
    };
})(window);