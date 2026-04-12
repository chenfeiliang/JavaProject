<template>
  <div class="home">
    <van-nav-bar title="财务记账" />

    <div class="quick-stats">
      <div class="stat-card">
        <div class="stat-label">今日收入</div>
        <div class="stat-value income">¥{{ todayIncome.toFixed(2) }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-label">今日支出</div>
        <div class="stat-value expense">¥{{ todayExpense.toFixed(2) }}</div>
      </div>
    </div>

    <div class="quick-actions">
      <van-grid :column-num="2" :gutter="12">
        <van-grid-item @click="$router.push('/record/add')">
          <van-icon name="plus" size="40" color="#07c160" />
          <div class="action-text">记一笔</div>
        </van-grid-item>
        <van-grid-item @click="$router.push('/record/list')">
          <van-icon name="notes-o" size="40" color="#1989fa" />
          <div class="action-text">明细</div>
        </van-grid-item>
        <van-grid-item @click="$router.push('/category/manage')">
          <van-icon name="apps-o" size="40" color="#ff976a" />
          <div class="action-text">分类管理</div>
        </van-grid-item>
        <van-grid-item @click="$router.push('/statistic')">
          <van-icon name="chart-trending-o" size="40" color="#ee0a24" />
          <div class="action-text">统计</div>
        </van-grid-item>
      </van-grid>
    </div>

    <div class="recent-records">
      <div class="section-title">最近记录</div>
      <van-list v-model:loading="loading" :finished="finished" @load="onLoad">
        <van-cell v-for="record in records" :key="record.id">
          <template #title>
            <div class="record-title">
              <span>{{ getCategoryName(record.categoryId) }}</span>
              <span :class="getCategoryType(record.categoryId) === 1 ? 'amount income' : 'amount expense'">
                {{ getCategoryType(record.categoryId) === 1 ? '+' : '-' }}¥{{ record.amount }}
              </span>
            </div>
          </template>
          <template #label>
            <div class="record-label">{{ record.recordDate }} {{ record.remark }}</div>
          </template>
        </van-cell>
      </van-list>
    </div>

    <van-tabbar v-model="active" fixed>
      <van-tabbar-item icon="home-o">首页</van-tabbar-item>
      <van-tabbar-item icon="add-o" @click="$router.push('/record/add')">记账</van-tabbar-item>
      <van-tabbar-item icon="chart-trending-o" @click="$router.push('/statistic')">统计</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { recordList } from '../api/record'
import { categoryList } from '../api/category'
import { useStore } from '../store'

const { state } = useStore()
const active = ref(0)
const loading = ref(false)
const finished = ref(false)
const records = ref([])
const todayIncome = ref(0)
const todayExpense = ref(0)
const categories = ref([])

onMounted(async () => {
  await loadCategories()
  await loadTodayStats()
})

const loadCategories = async () => {
  try {
    const res = await categoryList()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const formatDate = (date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const loadTodayStats = async () => {
  const today = formatDate(new Date())
  try {
    const res = await recordList({
      startDate: today,
      endDate: today,
      pageNum: 1,
      pageSize: 100
    })
    const list = res.data?.records || []
    todayIncome.value = list
      .filter(r => {
        const category = categories.value.find(c => c.id === r.categoryId)
        return category && category.categoryType === 1
      })
      .reduce((sum, r) => sum + Number(r.amount), 0)
    todayExpense.value = list
      .filter(r => {
        const category = categories.value.find(c => c.id === r.categoryId)
        return category && category.categoryType === 2
      })
      .reduce((sum, r) => sum + Number(r.amount), 0)
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

const onLoad = async () => {
  try {
    const res = await recordList({
      pageNum: records.value.length > 0 ? Math.ceil(records.value.length / 10) + 1 : 1,
      pageSize: 10
    })
    if (res.data?.records?.length === 0) {
      finished.value = true
    } else {
      records.value.push(...res.data.records)
    }
  } catch (error) {
    console.error('加载记录失败', error)
  } finally {
    loading.value = false
  }
}

const getCategoryName = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category?.categoryName || '未知'
}

const getCategoryType = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category?.categoryType || 2
}
</script>

<style scoped>
.home {
  padding-bottom: 50px;
}

.quick-stats {
  padding: 16px;
  background: #f7f8fa;
}

.stat-card {
  background: white;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin: 8px 0;
}

.stat-value.income {
  color: #ff976a;
}

.stat-value.expense {
  color: #07c160;
}

.quick-actions {
  padding: 16px;
  background: white;
  margin-top: 8px;
}

.action-text {
  margin-top: 8px;
  font-size: 14px;
}

.recent-records {
  margin-top: 8px;
  background: white;
}

.section-title {
  padding: 16px;
  font-size: 16px;
  font-weight: bold;
  border-bottom: 1px solid #eee;
}

.record-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.amount {
  font-weight: bold;
}

.amount.income {
  color: #ff976a;
}

.amount.expense {
  color: #07c160;
}

.record-label {
  color: #999;
  font-size: 12px;
  margin-top: 4px;
}
</style>
