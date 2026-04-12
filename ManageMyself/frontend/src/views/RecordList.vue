<template>
  <div class="record-list">
    <van-nav-bar title="记账明细" left-text="返回" left-arrow @click-left="$router.back()" />

    <div class="filter-bar">
      <van-dropdown-menu>
        <van-dropdown-item v-model="filter.dateRange" :options="dateOptions" @change="loadRecords" />
        <van-dropdown-item v-model="filter.type" :options="typeOptions" @change="loadRecords" />
      </van-dropdown-menu>
    </div>

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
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
          <template #right-icon>
            <van-icon name="delete-o" color="#ff4444" @click.stop="deleteRecord(record.id)" />
          </template>
        </van-cell>
        <van-empty v-if="records.length === 0 && !loading" description="暂无记录" />
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { showConfirmDialog, showToast } from 'vant'
import { recordList, recordDelete } from '../api/record'
import { categoryList } from '../api/category'

const filter = ref({
  dateRange: 'all',
  type: 'all'
})

const dateOptions = [
  { text: '全部日期', value: 'all' },
  { text: '今日', value: 'today' },
  { text: '本周', value: 'week' },
  { text: '本月', value: 'month' }
]

const typeOptions = [
  { text: '全部类型', value: 'all' },
  { text: '收入', value: 'income' },
  { text: '支出', value: 'expense' }
]

const refreshing = ref(false)
const loading = ref(false)
const finished = ref(false)
const records = ref([])
const categories = ref([])
const pageNum = ref(1)

onMounted(() => {
  loadCategories()
})

const loadCategories = async () => {
  try {
    const res = await categoryList()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const getDateRange = () => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)

  switch (filter.value.dateRange) {
    case 'today':
      return {
        startDate: today.toISOString().split('T')[0],
        endDate: today.toISOString().split('T')[0]
      }
    case 'week': {
      const start = new Date(today)
      start.setDate(today.getDate() - today.getDay())
      return {
        startDate: start.toISOString().split('T')[0],
        endDate: today.toISOString().split('T')[0]
      }
    }
    case 'month': {
      const start = new Date(today.getFullYear(), today.getMonth(), 1)
      return {
        startDate: start.toISOString().split('T')[0],
        endDate: today.toISOString().split('T')[0]
      }
    }
    default:
      return {}
  }
}

const getCategoryType = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category?.categoryType || 2
}

const getCategoryName = (categoryId) => {
  const category = categories.value.find(c => c.id === categoryId)
  return category?.categoryName || '未知'
}

const loadRecords = async (reset = true) => {
  if (reset) {
    pageNum.value = 1
    records.value = []
    finished.value = false
  }

  try {
    const dateRange = getDateRange()
    const params = {
      pageNum: pageNum.value,
      pageSize: 10,
      ...dateRange
    }

    const res = await recordList(params)
    const newRecords = res.data?.records || []

    if (newRecords.length === 0) {
      finished.value = true
    } else {
      records.value.push(...newRecords)
    }

    pageNum.value++
  } catch (error) {
    console.error('加载记录失败', error)
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

const onRefresh = () => {
  loadRecords()
}

const onLoad = () => {
  loadRecords(false)
}

const deleteRecord = async (id) => {
  try {
    await showConfirmDialog({
      title: '确认删除',
      message: '确定要删除这条记录吗？'
    })

    await recordDelete(id)
    showToast('删除成功')
    records.value = records.value.filter(r => r.id !== id)
  } catch (error) {
    if (error !== 'cancel') {
      showToast('删除失败')
    }
  }
}
</script>

<style scoped>
.record-list {
  min-height: 100vh;
  background: #f7f8fa;
}

.filter-bar {
  background: white;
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
