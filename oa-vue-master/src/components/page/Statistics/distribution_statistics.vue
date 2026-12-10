<template>
  <main class="content-main">
    <div class="filter-container card-search">
      <el-row :gutter="5">
        <el-col :span="8">
          <el-select v-model="dateTag" placeholder="请选择" @change="onsearch">
            <el-option
                label="本日统计"
                value="D">
            </el-option>
            <el-option
                label="本周统计"
                value="W">
            </el-option>
            <el-option
                label="本月统计"
                value="M">
            </el-option>
          </el-select>
        </el-col>
      </el-row>
    </div>

    <el-table v-loading="loading" :data="tableData" stripe border :header-cell-style="tableBgColor" size="medium">
      <el-table-column align="center" prop="userName" label="员工"  >
      </el-table-column>
      <el-table-column align="center" prop="allcateNum" label="分配数量"  >
      </el-table-column>
      <el-table-column align="center" prop="handlerNum" label="处理数量"  >
      </el-table-column>
    </el-table>

<!--    <footer class="footer clearfix">-->
<!--      <div class="pagination">-->
<!--        <el-pagination background @size-change="handleSizeChange" @current-change="handleCurrentChange"-->
<!--                       :page-sizes="[10, 15, 20, 25]" :page-size="limit" :current-page="page"-->
<!--                       layout="total, sizes, prev, pager, next, jumper"-->
<!--                       :total="total">-->
<!--        </el-pagination>-->
<!--      </div>-->
<!--    </footer>-->
  </main>
</template>

<script>
import style from "@/styles/variables.scss";

export default {
  data() {
    return {
      tableBgColor: {
        background: style.black,
        color: style.white,
        fontWeight: 400,
      },
      tableData: [],
      total: 0,
      /** 搜索字段 */
      dateTag:"D",
      loading: false,
      page: 1,
      limit: 10,
    }
  },
  mounted(){
    this.getdata( )
  },
  methods: {
    /** 列表数据 */
    getdata() {
      const self = this
      const data = {
        // page: self.page,
        // size: self.limit,
        dateTag:self.dateTag
      }
      self
          .$get(self.baseURL + self.site.process.allocateReport, data)
          .then(res => {
            if (res.code == 0) {
              // self.total = res.object.totalElements
              self.tableData = res.object
              self.loading = false
            }
          })
    },

    /** 翻页 */
    handleCurrentChange(val) {
      this.page = val;
      this.getdata();
    },
    handleSizeChange(val) {
      this.limit = val;
      this.getdata();
    },
    /** 搜索 */
    onsearch() {
      this.page = 1
      this.getdata()
    },
  }
}
</script>
<style lang="scss" scoped>
</style>