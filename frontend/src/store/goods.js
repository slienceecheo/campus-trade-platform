import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getGoodsListAPI, searchGoodsAPI } from '@/api/goods'

export const useGoodsStore = defineStore('goods', () => {
  const goodsList = ref([])
  const currentGoods = ref(null)
  const searchKeyword = ref('')
  const selectedCategory = ref('')
  const total = ref(0)
  const loading = ref(false)

  async function fetchGoodsList(page = 1, size = 10, category = '') {
    loading.value = true
    try {
      const res = await getGoodsListAPI(page, size, category)
      if (res.code === 200) {
        goodsList.value = res.data.records || []
        total.value = res.data.total || 0
      }
    } catch {
      goodsList.value = []
      total.value = 0
    } finally {
      loading.value = false
    }
  }

  async function searchGoods(keyword, category = '', page = 1, size = 10) {
    loading.value = true
    searchKeyword.value = keyword
    try {
      const res = await searchGoodsAPI(keyword, category, page, size)
      if (res.code === 200) {
        goodsList.value = res.data.records || []
        total.value = res.data.total || 0
      }
    } catch {
      goodsList.value = []
      total.value = 0
    } finally {
      loading.value = false
    }
  }

  return { goodsList, currentGoods, searchKeyword, selectedCategory, total, loading, fetchGoodsList, searchGoods }
})
