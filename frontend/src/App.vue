<template>
  <div class="container">
    <header class="header">
      <h1>私人画廊</h1>
      <p>探索精选艺术藏品</p>
    </header>

    <div class="filter-bar">
      <div class="filter-group">
        <label>关键词</label>
        <input v-model="filters.keyword" type="text" placeholder="搜索作品/艺术家" />
      </div>
      <div class="filter-group">
        <label>艺术家</label>
        <select v-model="filters.artist">
          <option value="">全部</option>
          <option v-for="a in artists" :key="a" :value="a">{{ a }}</option>
        </select>
      </div>
      <div class="filter-group">
        <label>材质</label>
        <select v-model="filters.material">
          <option value="">全部</option>
          <option v-for="m in materials" :key="m" :value="m">{{ m }}</option>
        </select>
      </div>
      <div class="filter-group">
        <label>年代</label>
        <select v-model="filters.creationYear">
          <option value="">全部</option>
          <option v-for="y in years" :key="y" :value="y">{{ y }}</option>
        </select>
      </div>
      <div class="filter-group">
        <label>状态</label>
        <select v-model="filters.status">
          <option value="">全部</option>
          <option value="IN_STOCK">在库</option>
          <option value="LOANED">外借</option>
        </select>
      </div>
      <button class="btn btn-primary" @click="search">搜索</button>
      <button class="btn btn-reset" @click="reset">重置</button>
    </div>

    <div v-if="loading && pageNum === 1" class="loading">加载中...</div>

    <div v-else-if="artworks.length === 0" class="no-data">暂无作品</div>

    <div v-else class="masonry">
      <div
        v-for="artwork in artworks"
        :key="artwork.id"
        class="artwork-card"
        @click="showDetail(artwork)"
      >
        <img
          v-if="artwork.coverImage"
          :src="artwork.coverImage"
          :alt="artwork.title"
          class="artwork-image"
        />
        <div
          v-else
          class="artwork-image"
          style="height: 200px; background: #f0f0f0; display: flex; align-items: center; justify-content: center; color: #999;"
        >
          暂无图片
        </div>
        <div class="artwork-info">
          <span
            class="status-tag"
            :class="artwork.status === 'IN_STOCK' ? 'status-in-stock' : 'status-loaned'"
          >
            {{ artwork.status === 'IN_STOCK' ? '在库' : '外借' }}
          </span>
          <h3 class="artwork-title">{{ artwork.title }}</h3>
          <p class="artwork-artist">{{ artwork.artist || '佚名' }}</p>
          <div class="artwork-meta">
            <span v-if="artwork.creationYear">{{ artwork.creationYear }}</span>
            <span v-if="artwork.material">{{ artwork.material }}</span>
            <span v-if="artwork.widthCm && artwork.heightCm">
              {{ artwork.widthCm }} × {{ artwork.heightCm }} cm
            </span>
          </div>
        </div>
      </div>
    </div>

    <div v-if="hasMore" class="load-more">
      <button class="btn-load" @click="loadMore" :disabled="loading">
        {{ loading ? '加载中...' : '加载更多' }}
      </button>
    </div>

    <div v-if="selectedArtwork" class="modal-overlay" @click.self="closeDetail">
      <div class="modal-content">
        <div class="modal-image">
          <img
            v-if="selectedArtwork.coverImage"
            :src="selectedArtwork.coverImage"
            :alt="selectedArtwork.title"
          />
        </div>
        <div class="modal-details">
          <button class="modal-close" @click="closeDetail">&times;</button>
          <span
            class="status-tag"
            :class="selectedArtwork.status === 'IN_STOCK' ? 'status-in-stock' : 'status-loaned'"
          >
            {{ selectedArtwork.status === 'IN_STOCK' ? '在库' : '外借' }}
          </span>
          <h2 class="modal-title">{{ selectedArtwork.title }}</h2>
          <p class="modal-artist">{{ selectedArtwork.artist || '佚名' }}</p>

          <div class="modal-row">
            <span class="modal-label">编号</span>
            <span class="modal-value">{{ selectedArtwork.artworkNo }}</span>
          </div>
          <div class="modal-row">
            <span class="modal-label">年代</span>
            <span class="modal-value">{{ selectedArtwork.creationYear || '-' }}</span>
          </div>
          <div class="modal-row">
            <span class="modal-label">材质</span>
            <span class="modal-value">{{ selectedArtwork.material || '-' }}</span>
          </div>
          <div class="modal-row">
            <span class="modal-label">尺寸</span>
            <span class="modal-value">
              {{ selectedArtwork.widthCm && selectedArtwork.heightCm
                ? selectedArtwork.widthCm + ' × ' + selectedArtwork.heightCm + ' cm'
                : '-' }}
            </span>
          </div>
          <div class="modal-row">
            <span class="modal-label">购入渠道</span>
            <span class="modal-value">{{ selectedArtwork.purchaseChannel || '-' }}</span>
          </div>
          <div class="modal-row">
            <span class="modal-label">购入日期</span>
            <span class="modal-value">{{ selectedArtwork.purchaseDate || '-' }}</span>
          </div>

          <div v-if="selectedArtwork.description" class="modal-desc">
            <p class="modal-desc-label">作品描述</p>
            <p class="modal-desc-text">{{ selectedArtwork.description }}</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'

const artworks = ref([])
const artists = ref([])
const materials = ref([])
const years = ref([])
const loading = ref(false)
const pageNum = ref(1)
const pageSize = 20
const total = ref(0)
const hasMore = ref(false)
const selectedArtwork = ref(null)

const filters = reactive({
  keyword: '',
  artist: '',
  material: '',
  creationYear: '',
  status: ''
})

const searchFilters = reactive({
  keyword: '',
  artist: '',
  material: '',
  creationYear: '',
  status: ''
})

const loadArtworks = async (reset = false) => {
  if (loading.value) return

  loading.value = true
  try {
    if (reset) {
      pageNum.value = 1
      artworks.value = []
    }

    const params = {
      ...searchFilters,
      pageNum: pageNum.value,
      pageSize: pageSize
    }

    const res = await axios.post('/api/artworks/public/page', params)

    if (res.data.code === 200) {
      const records = res.data.data.records || []
      artworks.value = reset ? records : [...artworks.value, ...records]
      total.value = res.data.data.total || 0
      hasMore.value = pageNum.value * pageSize < total.value
      pageNum.value++
    }
  } catch (e) {
    console.error('加载作品失败:', e)
  } finally {
    loading.value = false
  }
}

const loadFilters = async () => {
  try {
    const res = await axios.post('/api/artworks/public/page', { pageNum: 1, pageSize: 1000 })
    if (res.data.code === 200) {
      const records = res.data.data.records || []
      artists.value = [...new Set(records.map(a => a.artist).filter(Boolean))]
      materials.value = [...new Set(records.map(a => a.material).filter(Boolean))]
      years.value = [...new Set(records.map(a => a.creationYear).filter(Boolean))].sort()
    }
  } catch (e) {
    console.error('加载筛选条件失败:', e)
  }
}

const search = () => {
  Object.assign(searchFilters, filters)
  loadArtworks(true)
}

const reset = () => {
  filters.keyword = ''
  filters.artist = ''
  filters.material = ''
  filters.creationYear = ''
  filters.status = ''
  Object.assign(searchFilters, filters)
  loadArtworks(true)
}

const loadMore = () => {
  loadArtworks(false)
}

const showDetail = (artwork) => {
  selectedArtwork.value = artwork
  document.body.style.overflow = 'hidden'
}

const closeDetail = () => {
  selectedArtwork.value = null
  document.body.style.overflow = ''
}

onMounted(() => {
  loadArtworks(true)
  loadFilters()
})
</script>
