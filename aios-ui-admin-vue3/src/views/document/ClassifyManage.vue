<template>
  <ContentWrap>
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="分级标准" name="level">
        <ClassifyLevel />
      </el-tab-pane>
      <el-tab-pane label="数据分类" name="data-category">
        <DataCategory />
      </el-tab-pane>
      <el-tab-pane label="分类规则" name="rule">
        <ClassifyRule />
      </el-tab-pane>
    </el-tabs>
  </ContentWrap>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import ClassifyLevel from './ClassifyLevel.vue'
import DataCategory from './DataCategory.vue'
import ClassifyRule from './ClassifyRule.vue'

const activeTab = ref('level')
</script>
