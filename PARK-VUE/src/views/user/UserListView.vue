<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">用户列表</h2>
    <el-card>
      <el-table :data="[]" style="width: 100%">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="mobile" label="手机号" />
        <el-table-column prop="score" label="信用分" />
      </el-table>
    </el-card>
  </div>
</template>
