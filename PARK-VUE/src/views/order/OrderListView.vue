<template>
  <div>
    <h2 class="text-2xl font-bold mb-4">订单列表</h2>
    <el-card>
      <el-table :data="[]" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" />
        <el-table-column prop="user" label="用户" />
        <el-table-column prop="amount" label="金额" />
        <el-table-column prop="status" label="状态" />
        <el-table-column prop="createTime" label="创建时间" />
      </el-table>
    </el-card>
  </div>
</template>
