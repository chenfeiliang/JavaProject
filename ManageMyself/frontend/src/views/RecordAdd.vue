<template>
  <div class="record-add">
    <van-nav-bar title="记一笔" left-text="返回" left-arrow @click-left="$router.back()" />

    <van-form @submit="onSubmit">
      <van-cell-group inset>
        <van-field name="type" label="记账类型">
          <template #input>
            <van-radio-group v-model="form.recordType" direction="horizontal">
              <van-radio name="2" checked-color="#07c160">支出</van-radio>
              <van-radio name="1" checked-color="#ff976a">收入</van-radio>
            </van-radio-group>
          </template>
        </van-field>

        <van-field
          v-model="form.amount"
          name="amount"
          label="金额"
          type="number"
          placeholder="请输入金额"
          :rules="[{ required: true, message: '请输入金额' }]"
        />

        <van-field name="date" label="日期" readonly @click="showDatePicker = true">
          <template #input>
            <span>{{ formatDate(form.recordDate) }}</span>
          </template>
        </van-field>

        <van-field name="category" label="分类" readonly @click="showCategoryPicker = true">
          <template #input>
            <span>{{ selectedCategoryName }}</span>
          </template>
        </van-field>

        <van-field
          v-model="form.remark"
          name="remark"
          label="备注"
          type="textarea"
          rows="3"
          placeholder="请输入备注（可选）"
        />
      </van-cell-group>

      <div style="margin: 16px;">
        <van-button round block type="primary" native-type="submit">提交</van-button>
      </div>
    </van-form>

    <van-popup v-model:show="showDatePicker" position="bottom">
      <van-date-picker
        v-model="selectedDate"
        @confirm="onDateConfirm"
        @cancel="showDatePicker = false"
      />
    </van-popup>

    <van-popup v-model:show="showCategoryPicker" position="bottom">
      <van-picker
        :columns="categoryColumns"
        @confirm="onCategoryConfirm"
        @cancel="showCategoryPicker = false"
      />
    </van-popup>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { showToast } from 'vant'
import { recordAdd } from '../api/record'
import { categoryList } from '../api/category'

const form = ref({
  recordType: '2',
  amount: '',
  recordDate: new Date().toISOString().split('T')[0],
  categoryId: null,
  remark: ''
})

const showDatePicker = ref(false)
const showCategoryPicker = ref(false)
const selectedDate = ref([])
const categories = ref([])

const selectedCategoryName = computed(() => {
  const category = categories.value.find(c => c.id === form.value.categoryId)
  return category?.categoryName || '请选择分类'
})

const categoryColumns = computed(() => {
  return categories.value.map(c => ({
    text: c.categoryName,
    value: c.id
  }))
})

onMounted(async () => {
  await loadCategories()
  selectedDate.value = form.value.recordDate.split('-').map(Number)
})

const loadCategories = async () => {
  try {
    const res = await categoryList(Number(form.value.recordType))
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const formatDate = (date) => {
  return date
}

const onDateConfirm = ({ selectedValues }) => {
  form.value.recordDate = selectedValues.join('-')
  showDatePicker.value = false
}

const onCategoryConfirm = ({ selectedValues }) => {
  form.value.categoryId = selectedValues[0]
  showCategoryPicker.value = false
}

const onSubmit = async () => {
  if (!form.value.categoryId) {
    showToast('请选择分类')
    return
  }

  try {
    await recordAdd({
      categoryId: form.value.categoryId,
      amount: parseFloat(form.value.amount),
      recordDate: form.value.recordDate,
      remark: form.value.remark
    })
    showToast('记账成功')
    setTimeout(() => {
      window.history.back()
    }, 1000)
  } catch (error) {
    showToast('记账失败')
  }
}
</script>

<style scoped>
.record-add {
  min-height: 100vh;
  background: #f7f8fa;
}
</style>
