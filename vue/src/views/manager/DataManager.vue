<template>
  <div>
    <!-- 核心指标卡片 -->
    <div style="display: flex; grid-gap: 20px">
      <div class="card" style="padding: 20px; display: flex; flex: 1;">
        <div style="flex: 1;">
          <div style="font-size: 14px; color: #666; margin-bottom: 10px;">📄 乐谱总数</div>
          <div style="font-size: 28px; font-weight: bold; color: #1cb802">{{ data.count.totalGoods || 0 }}</div>
          <div style="font-size: 12px; color: #999; margin-top: 5px;">平台内容总量</div>
        </div>
      </div>
      
      <div class="card" style="padding: 20px; display: flex; flex: 1;">
        <div style="flex: 1;">
          <div style="font-size: 14px; color: #666; margin-bottom: 10px;">👥 用户总数</div>
          <div style="font-size: 28px; font-weight: bold; color: #009eff">{{ data.count.totalUsers || 0 }}</div>
          <div style="font-size: 12px; color: #999; margin-top: 5px;">注册用户规模</div>
        </div>
      </div>
      
      <div class="card" style="padding: 20px; display: flex; flex: 1;">
        <div style="flex: 1;">
          <div style="font-size: 14px; color: #666; margin-bottom: 10px;">📥 总下载量</div>
          <div style="font-size: 28px; font-weight: bold; color: #ff6b6b">{{ data.count.totalDownloads || 0 }}</div>
          <div style="font-size: 12px; color: #999; margin-top: 5px;">全站下载次数</div>
        </div>
      </div>
      
      <div class="card" style="padding: 20px; display: flex; flex: 1;">
        <div style="flex: 1;">
          <div style="font-size: 14px; color: #666; margin-bottom: 10px;">⭐ 总收藏数</div>
          <div style="font-size: 28px; font-weight: bold; color: #ffd43b">{{ data.count.totalCollects || 0 }}</div>
          <div style="font-size: 12px; color: #999; margin-top: 5px;">用户认可度</div>
        </div>
      </div>
      
      <div class="card" style="padding: 20px; display: flex; flex: 1;">
        <div style="flex: 1;">
          <div style="font-size: 14px; color: #666; margin-bottom: 10px;">💬 总评论数</div>
          <div style="font-size: 28px; font-weight: bold; color: #845ef7">{{ data.count.totalComments || 0 }}</div>
          <div style="font-size: 12px; color: #999; margin-top: 5px;">社区活跃度</div>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div style="margin-top: 10px; display: flex;grid-gap: 10px">
      <div id="line" style="flex: 1; padding: 20px; height: 500px;" class="card"></div>
      <div id="pie" style="flex: 1; padding: 20px; height: 500px;" class="card"></div>
    </div>
    
    <!-- 排行榜区域 -->
    <div style="margin-top: 10px; display: flex;grid-gap: 10px">
      <div class="card" style="flex: 1; padding: 20px;">
        <h3 style="margin-bottom: 15px; font-size: 16px;">🏆 活跃创作者 TOP10</h3>
        <el-table :data="data.creatorRankList" stripe size="small" 
          @sort-change="handleSortChange">
          <el-table-column type="index" label="排名" width="60" align="center"></el-table-column>
          <el-table-column prop="userName" label="用户名" min-width="50px" sortable></el-table-column>
          <el-table-column prop="goodsCount" label="作品数" width="80" align="center" sortable></el-table-column>
          <el-table-column prop="totalDownloads" label="下载量" width="190" align="center" sortable>
            <template #default="{ row }">
              <span style="color: #ff6b6b; font-weight: bold;">📥 {{ row.totalDownloads || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalCollects" label="收藏数" width="190" align="center" sortable>
            <template #default="{ row }">
              <span style="color: #ffd43b; font-weight: bold;">⭐ {{ row.totalCollects || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalComments" label="评论数" width="190" align="center" sortable>
            <template #default="{ row }">
              <span style="color: #1cb802; font-weight: bold;">💬 {{ row.totalComments || 0 }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="totalPopularity" label="总人气" width="180" align="center" sortable>
            <template #header>
              <div style="display: flex; align-items: center; justify-content: center; gap: 5px;">
                <span>总人气</span>
                <el-tooltip placement="top" style="cursor: pointer;">
                  <template #content>
                    <div style="max-width: 250px; line-height: 1.6;">
                      <div><strong>总人气计算方式：</strong></div>
                      <div>该用户上传的所有乐谱的：<br/>
                        📥 下载量 + ⭐ 收藏数 + 💬 评论数</div>
                      <div style="margin-top: 8px; color: #666; font-size: 12px;">
                        综合反映创作者的影响力和作品受欢迎程度
                      </div>
                    </div>
                  </template>
                  <el-icon style="vertical-align: middle; font-size: 16px;"><QuestionFilled /></el-icon>
                </el-tooltip>
              </div>
            </template>
            <template #default="{ row }">
              <span style="color: #845ef7; font-weight: bold;">{{ row.totalPopularity || 0 }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
    
    <!-- 投诉统计 -->
    <div style="margin-top: 10px;">
      <div class="card" style="padding: 20px;">
        <h3 style="margin-bottom: 15px; font-size: 16px;">📊 用户投诉分析</h3>
        <div style="display: flex; grid-gap: 30px;">
          <div style="text-align: center;">
            <div style="font-size: 36px; font-weight: bold; color: #ff6b6b;">{{ data.complaintStats.totalCount || 0 }}</div>
            <div style="font-size: 14px; color: #666; margin-top: 5px;">投诉总数</div>
          </div>
          <div style="text-align: center;">
            <div style="font-size: 36px; font-weight: bold; color: #1cb802;">{{ data.complaintStats.pendingCount || 0 }}</div>
            <div style="font-size: 14px; color: #666; margin-top: 5px;">待处理</div>
          </div>
          <div style="text-align: center;">
            <div style="font-size: 36px; font-weight: bold; color: #009eff;">{{ data.complaintStats.processedCount || 0 }}</div>
            <div style="font-size: 14px; color: #666; margin-top: 5px;">已处理</div>
          </div>
          <div style="flex: 1;">
            <div id="complaintBar" style="height: 200px;"></div>
          </div>
        </div>
      </div>
    </div>

  </div>
</template>

<script setup>

import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import * as echarts from 'echarts'

const data = reactive({
  count: {},
  hotRankList: [],
  creatorRankList: [],
  complaintStats: {}
});

const lineOption = {
  title: {
    text: '近 7 天乐谱新增趋势',
    left: 'center'
  },
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    left: 'left',
    data: ['新增乐谱数']
  },
  xAxis: {
    name: '日期',
    type: 'category',
    data: []
  },
  yAxis: {
    name: '数量（个）',
    type: 'value'
  },
  grid: {
    top: '20%',
    bottom:'10%'
  },
  series: [
    {
      name: '新增乐谱数',
      data: [],
      type: 'bar',
      barWidth: '40%',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#83bff6' },
          { offset: 0.5, color: '#188df0' },
          { offset: 1, color: '#188df0' }
        ])
      },
      smooth: true,
      markPoint: {
        data: [
          { type: 'max', name: 'Max' },
          { type: 'min', name: 'Min' }
        ]
      },
      markLine: {
        data: [{ type: 'average', name: 'Avg' }]
      }
    },
  ]
}

const pieOption = {
  title: {
    text: '分类乐谱分布统计',
    subtext: '各分类内容占比',
    left: 'center'
  },
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b} : {c}个 ({d}%)'
  },
  legend: {
    top: 0,
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: '乐谱数量',
      type: 'pie',
      center: ['50%', '60%'],
      radius: '50%',
      data: [],
      label: {
        show: true,
        formatter(param) {
          return param.name + ' (' + param.percent + '%)';
        }
      },
      emphasis: {
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.5)'
        }
      }
    }
  ]
}

// 投诉类型分布柱状图配置
const complaintBarOption = {
  title: {
    text: '投诉类型分布',
    left: 'center',
    top: 'top'
  },
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'shadow'
    }
  },
  xAxis: {
    type: 'category',
    data: ['内容举报', '用户举报', '评论举报'],
    name: '投诉类型'
  },
  yAxis: {
    type: 'value',
    name: '数量'
  },
  grid: {
    top: '25%',
    bottom: '15%'
  },
  series: [
    {
      name: '投诉数',
      type: 'bar',
      barWidth: '40%',
      data: [],
      itemStyle: {
        color: function(params) {
          const colors = ['#ff6b6b', '#ffa940', '#ffd43b'];
          return colors[params.dataIndex];
        }
      }
    }
  ]
}


// 加载核心指标数据
request.get('/count').then(res => {
  if (res.code === '200' && res.data) {
    data.count = res.data
  } else {
    // 提供默认值
    data.count = {
      totalGoods: 0,
      totalUsers: 0,
      totalViews: 0,
      totalCollects: 0,
      totalComments: 0
    }
  }
})

// 加载活跃创作者排行（默认按总人气）
const currentSortType = 'popularity'; // 记录当前排序类型
request.get('/user/creatorRank', {
  params: { type: currentSortType, limit: 10 }
}).then(res => {
  if (res.code === '200') {
    data.creatorRankList = res.data
  }
})

// 处理排序变化
const handleSortChange = ({ prop, order }) => {
  const sortTypeMap = {
    'userName': 'count', // 用户名默认按作品数排
    'goodsCount': 'count',
    'totalDownloads': 'downloads',
    'totalCollects': 'collects',
    'totalComments': 'comments',
    'totalPopularity': 'popularity'
  }
  
  const sortType = sortTypeMap[prop] || 'popularity'
  request.get('/user/creatorRank', {
    params: { type: sortType, limit: 10 }
  }).then(res => {
    if (res.code === '200') {
      data.creatorRankList = res.data
    }
  })
}

// 加载投诉统计
request.get('/complaint/statistics').then(res => {
  if (res.code === '200') {
    data.complaintStats = res.data
  }
})

// 等页面所有元素加载完成后再设置 echarts 图表
onMounted(() => {
  // 折线图 - 乐谱新增趋势
  let lineDom = document.getElementById('line')
  let lineChart = echarts.init(lineDom)
  request.get('/selectLine').then(res => {
    if (res.code === '200' && res.data && res.data.date) {
      lineOption.xAxis.data = res.data.date
      lineOption.series[0].data = res.data.goodsCount || []
      lineChart.setOption(lineOption)
    }
  })

  // 饼图 - 分类分布
  let pieDom = document.getElementById('pie')
  let pieChart = echarts.init(pieDom)
  request.get('/selectPie').then(res => {
    if (res.code === '200' && res.data) {
      pieOption.series[0].data = res.data
      pieChart.setOption(pieOption)
    }
  })
  
  // 投诉类型分布柱状图
  let complaintBarDom = document.getElementById('complaintBar')
  let complaintBarChart = echarts.init(complaintBarDom)
  if (data.complaintStats && data.complaintStats.typeDistribution) {
    const dist = data.complaintStats.typeDistribution
    complaintBarOption.series[0].data = [
      dist['内容举报'] || 0,
      dist['用户举报'] || 0,
      dist['评论举报'] || 0
    ]
    complaintBarChart.setOption(complaintBarOption)
  }
})
</script>