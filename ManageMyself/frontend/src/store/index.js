import { reactive } from 'vue'

const state = reactive({
  categories: [],
  selectedDate: new Date(),
  recordType: 2 // 1=收入 2=支出
})

export const useStore = () => {
  return { state }
}
