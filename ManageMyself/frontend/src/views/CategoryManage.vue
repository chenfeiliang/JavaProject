<template>
  <div class="category-manage">
    <van-nav-bar title="分类管理" left-text="返回" left-arrow @click-left="$router.back()" />

    <van-tabs v-model:active="activeTab">
      <van-tab title="支出" name="2">
        <van-button type="primary" size="small" @click="showAddDialog" style="margin: 16px;">添加分类</van-button>
        <van-cell-group>
          <van-swipe-cell v-for="category in expenseCategories" :key="category.id">
            <van-cell :title="category.categoryName" />
            <template #right>
              <van-button square text="删除" type="danger" @click="deleteCategory(category.id)" />
            </template>
          </van-swipe-cell>
        </van-cell-group>
      </van-tab>

      <van-tab title="收入" name="1">
        <van-button type="primary" size="small" @click="showAddDialog" style="margin: 16px;">添加分类</van-button>
        <van-cell-group>
          <van-swipe-cell v-for="category in incomeCategories" :key="category.id">
            <van-cell :title="category.categoryName" />
            <template #right>
              <van-button square text="删除" type="danger" @click="deleteCategory(category.id)" />
            </template>
          </van-swipe-cell>
        </van-cell-group>
      </van-tab>
    </van-tabs>

    <van-dialog v-model:show="showDialog" title="添加分类" show-cancel-button @confirm="onConfirm">
      <van-field v-model="newCategoryName" placeholder="请输入分类名称" />
    </van-dialog>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { showConfirmDialog, showToast } from 'vant'
import { categoryList, categoryAdd, categoryDelete } from '../api/category'

const activeTab = ref('2')
const showDialog = ref(false)
const newCategoryName = ref('')
const categories = ref([])

const expenseCategories = computed(() => {
  return categories.value.filter(c => c.categoryType === 2)
})

const incomeCategories = computed(() => {
  return categories.value.filter(c => c.categoryType === 1)
})

const loadCategories = async () => {
  try {
    const res = await categoryList()
    categories.value = res.data || []
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const showAddDialog = () => {
  newCategoryName.value = ''
  showDialog.value = true
}

const onConfirm = async () => {
  if (!newCategoryName.value.trim()) {
    showToast('请输入分类名称')
    return
  }

  try {
    await categoryAdd({
      categoryName: newCategoryName.value,
      categoryType: Number(activeTab.value)
    })
    showToast('添加成功')
    await loadCategories()
  } catch (error) {
    showToast('添加失败')
  }
}

const deleteCategory = async (id) => {
  try {
    await showConfirmDialog({
      title: '确认删除',
      message: '确定要删除这个分类吗？'
    })

    await categoryDelete(id)
    showToast('删除成功')
    await loadCategories()
  } catch (error) {
    if (error !== 'cancel') {
      showToast('删除失败')
    }
  }
}

loadCategories()
</script>

<style scoped>
.category-manage {
  min-height: 100vh;
  background: #f7f8fa;
}
</style>
