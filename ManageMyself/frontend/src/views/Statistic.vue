<template>
  <div class="statistic">
    <van-nav-bar title="统计" left-text="返回" left-arrow @click-left="$router.back()" />

    <div class="date-filter">
      <van-dropdown-menu>
        <van-dropdown-item v-model="dateRange" :options="dateOptions" @change="loadStatistic" />
      </van-dropdown-menu>
    </div>

    <div class="summary-cards">
      <div class="card income">
        <div class="card-title">总收入</div>
        <div class="card-value">¥{{ (statistic.totalIncome || 0).toFixed(2) }}</div>
      </div>
      <div class="card expense">
        <div class="card-title">总支出</div>
        <div class="card-value">¥{{ (statistic.totalExpense || 0).toFixed(2) }}</div>
      </div>
      <div class="card balance">
        <div class="card-title">收支差额</div>
        <div class="card-value" :class="(statistic.balance || 0) >= 0 ? 'positive' : 'negative'">
          ¥{{ (statistic.balance || 0).toFixed(2) }}
        </div>
      </div>
    </div>

    <div class="category-stats">
      <van-divider>分类统计</van-divider>
      <van-collapse v-model="activeCollapse">
        <van-collapse-item title="支出分类" name="expense">
          <van-cell
            v-for="item in expenseStats"
            :key="item.categoryId"
            :title="item.categoryName"
            :value="'¥' + item.amount.toFixed(2)"
          />
          <van-empty v-if="expenseStats.length === 0" description="暂无数据" />
        </van-collapse-item>
        <van-collapse-item title="收入分类" name="income">
          <van-cell
            v-for="item in incomeStats"
            :key="item.categoryId"
            :title="item.categoryName"
            :value="'¥' + item.amount.toFixed(2)"
          />
          <van-empty v-if="incomeStats.length === 0" description="暂无数据" />
        </van-collapse-item>
      </van-collapse>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { statistic as fetchStatistic } from '../api/statistic'

const dateRange = ref('month')
const activeCollapse = ref(['expense'])
const statisticData = ref({})

const dateOptions = [
  { text: '今日', value: 'today' },
  { text: '本周', value: 'week' },
  { text: '本月', value: 'month' },
  { text: '全部', value: 'all' }
]

const statistic = computed(() => {
  return statisticData.value.data || {}
})

const expenseStats = computed(() => {
  return (statistic.value.categoryStats || []).filter(item => item.type === 2)
})

const incomeStats = computed(() => {
  return (statistic.value.categoryStats || []).filter(item => item.type === 1)
})

const formatDate = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const getDateRange = () => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)

  switch (dateRange.value) {
    case 'today':
      return {
        startDate: formatDate(today),
        endDate: formatDate(today)
      }
    case 'week': {
      const start = new Date(today)
      start.setDate(today.getDate() - today.getDay())
      return {
        startDate: formatDate(start),
        endDate: formatDate(today)
      }
    }
    case 'month': {
      const start = new Date(today.getFullYear(), today.getMonth(), 1)
      return {
        startDate: formatDate(start),
        endDate: formatDate(today)
      }
    }
    case 'all':
      return {}
    default:
      return {}
  }
}

const loadStatistic = async () => {
  try {
    const dateRangeParams = getDateRange()
    statisticData.value = await fetchStatistic(dateRangeParams)
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

loadStatistic()
</script>

<style scoped>
.statistic {
  min-height: 100vh;
  background: #f7f8fa;
}

.date-filter {
  background: white;
}

.summary-cards {
  padding: 16px;
  background: white;
  margin-top: 8px;
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 12px;
}

.card {
  text-align: center;
  padding: 16px 8px;
  border-radius: 8px;
}

.card.income {
  background: #fff5f0;
}

.card.expense {
  background: #f0f9ff;
}

.card.balance {
  background: #fafafa;
}

.card-title {
  font-size: 12px;
  color: #666;
  margin-bottom: 8px;
}

.card-value {
  font-size: 16px;
  font-weight: bold;
}

.card.balance .card-value.positive {
  color: #ff976a;
}

.card.balance .card-value.negative {
  color: #07c160;
}

.category-stats {
  margin-top: 16px;
  background: white;
}
</style>
