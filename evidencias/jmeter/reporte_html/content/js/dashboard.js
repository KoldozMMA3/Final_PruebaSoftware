/*
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
*/
var showControllersOnly = false;
var seriesFilter = "";
var filtersOnlySampleSeries = true;

/*
 * Add header in statistics table to group metrics by category
 * format
 *
 */
function summaryTableHeader(header) {
    var newRow = header.insertRow(-1);
    newRow.className = "tablesorter-no-sort";
    var cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Requests";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 3;
    cell.innerHTML = "Executions";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 7;
    cell.innerHTML = "Response Times (ms)";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 1;
    cell.innerHTML = "Throughput";
    newRow.appendChild(cell);

    cell = document.createElement('th');
    cell.setAttribute("data-sorter", false);
    cell.colSpan = 2;
    cell.innerHTML = "Network (KB/sec)";
    newRow.appendChild(cell);
}

/*
 * Populates the table identified by id parameter with the specified data and
 * format
 *
 */
function createTable(table, info, formatter, defaultSorts, seriesIndex, headerCreator) {
    var tableRef = table[0];

    // Create header and populate it with data.titles array
    var header = tableRef.createTHead();

    // Call callback is available
    if(headerCreator) {
        headerCreator(header);
    }

    var newRow = header.insertRow(-1);
    for (var index = 0; index < info.titles.length; index++) {
        var cell = document.createElement('th');
        cell.innerHTML = info.titles[index];
        newRow.appendChild(cell);
    }

    var tBody;

    // Create overall body if defined
    if(info.overall){
        tBody = document.createElement('tbody');
        tBody.className = "tablesorter-no-sort";
        tableRef.appendChild(tBody);
        var newRow = tBody.insertRow(-1);
        var data = info.overall.data;
        for(var index=0;index < data.length; index++){
            var cell = newRow.insertCell(-1);
            cell.innerHTML = formatter ? formatter(index, data[index]): data[index];
        }
    }

    // Create regular body
    tBody = document.createElement('tbody');
    tableRef.appendChild(tBody);

    var regexp;
    if(seriesFilter) {
        regexp = new RegExp(seriesFilter, 'i');
    }
    // Populate body with data.items array
    for(var index=0; index < info.items.length; index++){
        var item = info.items[index];
        if((!regexp || filtersOnlySampleSeries && !info.supportsControllersDiscrimination || regexp.test(item.data[seriesIndex]))
                &&
                (!showControllersOnly || !info.supportsControllersDiscrimination || item.isController)){
            if(item.data.length > 0) {
                var newRow = tBody.insertRow(-1);
                for(var col=0; col < item.data.length; col++){
                    var cell = newRow.insertCell(-1);
                    cell.innerHTML = formatter ? formatter(col, item.data[col]) : item.data[col];
                }
            }
        }
    }

    // Add support of columns sort
    table.tablesorter({sortList : defaultSorts});
}

$(document).ready(function() {

    // Customize table sorter default options
    $.extend( $.tablesorter.defaults, {
        theme: 'blue',
        cssInfoBlock: "tablesorter-no-sort",
        widthFixed: true,
        widgets: ['zebra']
    });

    var data = {"OkPercent": 100.0, "KoPercent": 0.0};
    var dataset = [
        {
            "label" : "FAIL",
            "data" : data.KoPercent,
            "color" : "#FF6347"
        },
        {
            "label" : "PASS",
            "data" : data.OkPercent,
            "color" : "#9ACD32"
        }];
    $.plot($("#flot-requests-summary"), dataset, {
        series : {
            pie : {
                show : true,
                radius : 1,
                label : {
                    show : true,
                    radius : 3 / 4,
                    formatter : function(label, series) {
                        return '<div style="font-size:8pt;text-align:center;padding:2px;color:white;">'
                            + label
                            + '<br/>'
                            + Math.round10(series.percent, -2)
                            + '%</div>';
                    },
                    background : {
                        opacity : 0.5,
                        color : '#000'
                    }
                }
            }
        },
        legend : {
            show : true
        }
    });

    // Creates APDEX table
    createTable($("#apdexTable"), {"supportsControllersDiscrimination": true, "overall": {"data": [0.92, 500, 1500, "Total"], "isController": false}, "titles": ["Apdex", "T (Toleration threshold)", "F (Frustration threshold)", "Label"], "items": [{"data": [0.5, 500, 1500, "S07_Filtrar_Ordenar_Personajes"], "isController": false}, {"data": [1.0, 500, 1500, "S10_Buscar_Hechizo_Expelliarmus"], "isController": false}, {"data": [1.0, 500, 1500, "S04_Detalle_Capitulo"], "isController": false}, {"data": [1.0, 500, 1500, "S03_Listar_Capitulos_Libro"], "isController": false}, {"data": [0.95, 500, 1500, "S05_Listar_Personajes_Paginados"], "isController": false}, {"data": [1.0, 500, 1500, "S08_Listar_Peliculas"], "isController": false}, {"data": [0.75, 500, 1500, "S01_Listar_Libros"], "isController": false}, {"data": [1.0, 500, 1500, "S06_Detalle_Personaje"], "isController": false}, {"data": [1.0, 500, 1500, "S02_Detalle_Libro"], "isController": false}, {"data": [1.0, 500, 1500, "S09_Listar_Pociones"], "isController": false}]}, function(index, item){
        switch(index){
            case 0:
                item = item.toFixed(3);
                break;
            case 1:
            case 2:
                item = formatDuration(item);
                break;
        }
        return item;
    }, [[0, 0]], 3);

    // Create statistics table
    createTable($("#statisticsTable"), {"supportsControllersDiscrimination": true, "overall": {"data": ["Total", 100, 0, 0.0, 326.07000000000005, 205, 1213, 214.0, 634.0, 812.8499999999999, 1209.329999999998, 7.072135785007072, 123.22091584158416, 1.3598667344413011], "isController": false}, "titles": ["Label", "#Samples", "FAIL", "Error %", "Average", "Min", "Max", "Median", "90th pct", "95th pct", "99th pct", "Transactions/s", "Received", "Sent"], "items": [{"data": ["S07_Filtrar_Ordenar_Personajes", 10, 0, 0.0, 653.6, 620, 841, 634.0, 821.9000000000001, 841.0, 841.0, 1.074922068150059, 85.61481343383853, 0.21624408792862515], "isController": false}, {"data": ["S10_Buscar_Hechizo_Expelliarmus", 10, 0, 0.0, 211.5, 207, 225, 210.5, 224.0, 225.0, 225.0, 1.1535355865728458, 1.7505803725919944, 0.22980591763755912], "isController": false}, {"data": ["S04_Detalle_Capitulo", 10, 0, 0.0, 210.89999999999998, 206, 222, 210.0, 221.2, 222.0, 222.0, 1.1535355865728458, 2.1809032183642865, 0.2748659014880609], "isController": false}, {"data": ["S03_Listar_Capitulos_Libro", 10, 0, 0.0, 321.2, 212, 419, 339.5, 418.9, 419.0, 419.0, 1.1532695190866105, 19.483947929881214, 0.23313163129973477], "isController": false}, {"data": ["S05_Listar_Personajes_Paginados", 10, 0, 0.0, 356.70000000000005, 214, 607, 408.0, 589.1, 607.0, 607.0, 1.126506702714881, 21.543340585220232, 0.22332115297961022], "isController": false}, {"data": ["S08_Listar_Peliculas", 10, 0, 0.0, 214.9, 205, 251, 212.0, 247.4, 251.0, 251.0, 1.1531365313653137, 19.638230439921585, 0.18242980281365312], "isController": false}, {"data": ["S01_Listar_Libros", 10, 0, 0.0, 659.7, 406, 1213, 624.0, 1176.3000000000002, 1213.0, 1213.0, 1.050420168067227, 21.74595424107143, 0.16515395220588236], "isController": false}, {"data": ["S06_Detalle_Personaje", 10, 0, 0.0, 207.8, 205, 211, 207.0, 210.9, 211.0, 211.0, 1.1275228323373547, 2.0061978520690045, 0.22352259273875297], "isController": false}, {"data": ["S02_Detalle_Libro", 10, 0, 0.0, 212.4, 206, 235, 209.5, 233.20000000000002, 235.0, 235.0, 1.1809163911195086, 3.5392894573689184, 0.22834125531412375], "isController": false}, {"data": ["S09_Listar_Pociones", 10, 0, 0.0, 212.0, 207, 215, 213.5, 215.0, 215.0, 215.0, 1.1532695190866105, 14.59043615211625, 0.2038493974166763], "isController": false}]}, function(index, item){
        switch(index){
            // Errors pct
            case 3:
                item = item.toFixed(2) + '%';
                break;
            // Mean
            case 4:
            // Mean
            case 7:
            // Median
            case 8:
            // Percentile 1
            case 9:
            // Percentile 2
            case 10:
            // Percentile 3
            case 11:
            // Throughput
            case 12:
            // Kbytes/s
            case 13:
            // Sent Kbytes/s
                item = item.toFixed(2);
                break;
        }
        return item;
    }, [[0, 0]], 0, summaryTableHeader);

    // Create error table
    createTable($("#errorsTable"), {"supportsControllersDiscrimination": false, "titles": ["Type of error", "Number of errors", "% in errors", "% in all samples"], "items": []}, function(index, item){
        switch(index){
            case 2:
            case 3:
                item = item.toFixed(2) + '%';
                break;
        }
        return item;
    }, [[1, 1]]);

        // Create top5 errors by sampler
    createTable($("#top5ErrorsBySamplerTable"), {"supportsControllersDiscrimination": false, "overall": {"data": ["Total", 100, 0, "", "", "", "", "", "", "", "", "", ""], "isController": false}, "titles": ["Sample", "#Samples", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors", "Error", "#Errors"], "items": [{"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}, {"data": [], "isController": false}]}, function(index, item){
        return item;
    }, [[0, 0]], 0);

});
