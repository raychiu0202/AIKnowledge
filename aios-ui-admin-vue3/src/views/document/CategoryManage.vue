<template>
  <ContentWrap>
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="分类目录" name="category">
        <Category />
      </el-tab-pane>
      <el-tab-pane label="标签管理" name="tag">
        <Tag />
      </el-tab-pane>
    </el-tabs>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import Category from './Category.vue'
import Tag from './Tag.vue'

const activeTab = ref('category')
</script>
