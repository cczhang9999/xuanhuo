<template>
	<div id="rep_sys">
		<!-- 系统报表 -->
		<!-- 系统报表[{{fData.curYear}}-{{fData.curMonth}}-{{fData.curDate}}]: {{data.years}} -->
		<div class="rs_tit">
			<div class="rs_t_years">
				年份：
				<el-select v-model="fData.year" style="width: 100px;" size="small" @change="changeYear">
					<el-option v-for="(y, yInd) in data.years" :label="y" :value="y" :key="yInd" />
				</el-select>
			</div>
			<template v-if="data.hisObj[fData.year] && data.hisObj[fData.year].conf.monthSel">
				<div class="rs_t_months">
					月份：
					<el-select v-model="data.hisObj[fData.year].conf.monthSel" style="width: 100px;" size="small" @change="changeMonth">
						<el-option v-for="(m, mInd) in data.hisObj[fData.year].conf.months" :label="m" :value="m" :key="mInd" />
					</el-select>
				</div>
			</template>
			<div class="rs_t_blank"></div>
			<div class="rs_t_pdf">
				<el-button type="primary" size="medium" @click="()=>this.importOverviewData()">导出当前页面为pdf</el-button>
			</div>
		</div>
		<div id="rep_sys_cont" class="rs_cont">
			<!-- <div v-if="fData.year === fData.curYear" class="rs_c_mon">
				各系统当前月数据指标
				<el-divider></el-divider>
				<div class="rs_cm_eles">
					<template v-for="(se, sk) in data.monthObj">
						<div class="rs_cm_base" :key="'se_' + sk">
							<div class="rs_cm_ele">
								<div class="rs_cme_tit">{{sk}}</div>

								<el-table :data="se.mpArr" :show-header="false" :span-method="monTableSpan" :cell-class-name="monTableCellStyle">
									<el-table-column prop="param" label="模块指标" :width="se.mpaConf.pLen"></el-table-column>
									<el-table-column prop="number" label="当月数据" :width="se.mpaConf.nLen"></el-table-column>
									<el-table-column prop="change" label="上月数据" :width="se.mpaConf.cLen"></el-table-column>
									<el-table-column prop="changeRatio" label="指标" :width="se.mpaConf.crLen"></el-table-column>
								</el-table>

							</div>
						</div>
					</template>
					<template v-for="(be, bk) in data.blMon">
						<div class="rs_cm_base" :key="'be_' + bk">
							<div class="rs_cm_ele_b">
							</div>
						</div>
					</template>
				</div>
			</div> -->
			<div v-if="data.hisObj[fData.year] && data.hisObj[fData.year].conf.monthSel && data.hisObj[fData.year + '_' + data.hisObj[fData.year].conf.monthSel]" class="rs_c_mon">
				<template v-if="fData.year === fData.curYear">
					<template v-if="fData.curMonth === data.hisObj[fData.year].conf.monthSel">
						各系统当月数据指标
					</template>
					<template v-else>
						各系统今年{{data.hisObj[fData.year].conf.monthSel}}月数据指标
					</template>
				</template>
				<template v-else>
					各系统{{fData.year}}年{{data.hisObj[fData.year].conf.monthSel}}月数据指标
				</template>
				<el-divider></el-divider>
				<div class="rs_cm_eles">
					<template v-for="(se, sk) in data.hisObj[fData.year + '_' + data.hisObj[fData.year].conf.monthSel]">
						<div class="rs_cm_base" :style="{minWidth: data.hisObj[fData.year + '_' + data.hisObj[fData.year].conf.monthSel + '_ew'] + 'px'}" :key="'se_' + sk">
							<div class="rs_cm_ele">
								<div class="rs_cme_tit">{{sk}}</div>

								<el-table :data="se.mpArr" :show-header="false" :span-method="monTableSpan" :cell-class-name="monTableCellStyle">
									<el-table-column label="模块指标" :width="se.mpaConf.pLen">
										<template slot-scope="scope">
											<template v-if="scope.row.uuid">
												<el-tooltip effect="dark" :content="scope.row.description" placement="top-start">
													<div style="width: 100%; height: 100%;">
														{{scope.row.param}}
													</div>
												</el-tooltip>
											</template>
											<template v-else>
												{{scope.row.param}}
											</template>
										</template>
									</el-table-column>
									<el-table-column prop="number" label="当月数据" :width="se.mpaConf.nLen"></el-table-column>
									<el-table-column prop="change" label="上月数据" :width="se.mpaConf.cLen"></el-table-column>
									<el-table-column prop="changeRatio" label="指标" :width="se.mpaConf.crLen"></el-table-column>
								</el-table>

							</div>
						</div>
					</template>
					<template v-for="(be, bk) in data.blMon">
						<div class="rs_cm_base" :style="{minWidth: data.hisObj[fData.year + '_' + data.hisObj[fData.year].conf.monthSel + '_ew'] + 'px'}" :key="'be_' + bk">
							<div class="rs_cm_ele_b">
							</div>
						</div>
					</template>
				</div>
			</div>
			<div class="rs_c_yea">
				各系统{{fData.year}}年数据指标统计
				<el-divider></el-divider>
				<template v-if="data.hisObj[fData.year]">
					<template v-for="(sysData, lKey) in data.hisObj[fData.year]">
						<div :key="'ss_' + lKey">
							<div class="el-checkbox-group rs_cy_gcl">
								<el-checkbox-button v-model="sysData.allSysSel" size="medium" label="全选" @change="changeSysAllSel(sysData)">全选 ({{sysData.paramTot}})</el-checkbox-button>
							</div>
							<el-checkbox-group v-model="sysData.sysSels" class="rs_cy_gcr" size="medium" @change="changeSysSel(sysData)">
								<el-checkbox-button v-for="sn in sysData.allSysName" :label="sn.v" :key="'sn_' + sn.v">{{sn.n}}</el-checkbox-button>
							</el-checkbox-group>
						</div>
						<!-- 表部分 -->
						<template v-for="(sysObj, sInd) in sysData.sysArr">
							<template v-if="sysData.sysSels.indexOf(sInd) !== -1">
								<div class="rs_cy_table" :key="'st_' + lKey + '_' + sInd">
									<div class="rs_cyt_tit">{{sInd}}</div>
									<!-- 历史数据表格 -->
									<el-table :data="sysObj" :header-cell-style="tableBgColor" :span-method="tableSpan" :cell-class-name="tableCellStyle" size="medium" stripe border>
										<!-- <el-table-column prop="system" label="数据来源系统" width="120"></el-table-column> -->
										<el-table-column prop="module" label="模块" width="160"></el-table-column>
										<el-table-column prop="param" label="指标名称" width="240"></el-table-column>

										<template v-if="canEdit">
											<el-table-column label="1月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 1)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '1')">
															{{scope.row['1']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['1']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="2" label="2月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 2)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '2')">
															{{scope.row['2']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['2']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="3" label="3月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 3)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '3')">
															{{scope.row['3']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['3']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="4" label="4月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 4)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '4')">
															{{scope.row['4']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['4']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="5" label="5月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 5)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '5')">
															{{scope.row['5']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['5']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="6" label="6月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 6)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '6')">
															{{scope.row['6']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['6']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="7" label="7月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 7)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '7')">
															{{scope.row['7']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['7']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="8" label="8月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 8)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '8')">
															{{scope.row['8']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['8']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="9" label="9月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 9)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '9')">
															{{scope.row['9']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['9']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="10" label="10月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 10)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '10')">
															{{scope.row['10']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['10']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="11" label="11月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="(fData.year < fData.curYear) || (fData.year === fData.curYear && fData.curMonth > 11)"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '11')">
															{{scope.row['11']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['11']}}
													</template>
												</template>
											</el-table-column>
											<el-table-column prop="12" label="12月" width="88" align="center">
												<template slot-scope="scope">
													<template v-if="fData.year < fData.curYear"><!-- 可被修改 -->
														<div class="rs_ct_cli" @dblclick="changeValue(scope.row, '12')">
															{{scope.row['12']}}
														</div>
													</template>
													<template v-else>
														{{scope.row['12']}}
													</template>
												</template>
											</el-table-column>
										</template>
										<template v-else>
											<el-table-column prop="1" label="1月" width="88" align="center"></el-table-column>
											<el-table-column prop="2" label="2月" width="88" align="center"></el-table-column>
											<el-table-column prop="3" label="3月" width="88" align="center"></el-table-column>
											<el-table-column prop="4" label="4月" width="88" align="center"></el-table-column>
											<el-table-column prop="5" label="5月" width="88" align="center"></el-table-column>
											<el-table-column prop="6" label="6月" width="88" align="center"></el-table-column>
											<el-table-column prop="7" label="7月" width="88" align="center"></el-table-column>
											<el-table-column prop="8" label="8月" width="88" align="center"></el-table-column>
											<el-table-column prop="9" label="9月" width="88" align="center"></el-table-column>
											<el-table-column prop="10" label="10月" width="88" align="center"></el-table-column>
											<el-table-column prop="11" label="11月" width="88" align="center"></el-table-column>
											<el-table-column prop="12" label="12月" width="88" align="center"></el-table-column>
										</template>

										<el-table-column prop="description" label="定义"></el-table-column>
										<!-- <el-table-column prop="system" label="有修正" width="64" align="center">
											<template slot-scope="scope">
												{{((scope.row.correct + '') === '1') ? '是' : '-'}}
											</template>
										</el-table-column> -->
									</el-table>

								</div>
							</template>
						</template>
					</template>
				</template>
			</div>
						
			<div class="rs_c_yea">
				各系统{{fData.year}}年数据指标柱状图
				<el-divider></el-divider>
				<template v-if="data.hisObj[fData.year]">
					<template v-for="(sysData, lKey) in data.hisObj[fData.year]">
						<!-- 柱状图部分 -->
						<template v-for="(sysObj, sInd) in sysData.sysArr">
							<template v-if="sysData.sysSels.indexOf(sInd) !== -1">
								<div class="rs_cy_table" :key="'szt_' + lKey + '_' + sInd">
									<!-- 柱状图 -->
									<div class="rs_cyt_ztu">
										<template v-for="(sys, sdInd) in sysObj">
											<div :id="'ztu_'+sys.uuid" class="rs_cyt_zele" :key="'tz_' + sdInd">
												{{sys.system}}_{{sys.module}}_{{sys.param}}: 柱状
											</div>
											{{sys | readyZhu}}
										</template>
									</div>
								</div>
							</template>
						</template>
					</template>
				</template>
			</div>
						
			<div class="rs_c_yea">
				各系统{{fData.year}}年数据指标饼状图
				<el-divider></el-divider>
				<template v-if="data.hisObj[fData.year]">
					<template v-for="(sysData, lKey) in data.hisObj[fData.year]">
						<!-- 饼状图部分 -->
						<template v-for="(sysObj, sInd) in sysData.sysArr">
							<template v-if="sysData.sysSels.indexOf(sInd) !== -1">
								<div class="rs_cy_table" :key="'sbt_' + lKey + '_' + sInd">
									<!-- 饼状图 -->
									<div class="rs_cyt_btu">
										<template v-for="(sys, sdInd) in sysObj">
											<div :id="'btu_'+sys.uuid" class="rs_cyt_bele" :key="'tb_' + sdInd">
												{{sys.system}}_{{sys.module}}_{{sys.param}}: 饼状
											</div>
											{{sys | readyBing}}
										</template>
										<template v-for="(be, bk) in data.blBing">
											<div class="rs_cyt_bele_b" :key="'be_' + bk">
											</div>
										</template>
									</div>
								</div>
							</template>
						</template>

					</template>
				</template>
			</div>
		</div>
		<!-- <div>
			years[{{fData.curYear}}-{{fData.curMonth}}-{{fData.curDate}}]: {{data.years}}
		</div> -->
		<!-- <div>
			monthObj: {{data.monthObj}}
		</div> -->
		<!-- <div>
			hisObj: {{data.hisObj}}
		</div> -->
		
		<el-dialog :visible.sync="dlg.edit" :close-on-click-modal="false" width="680px">
			<div slot="title">
				<div class="title_icon">
					<i class="el-icon-edit"></i>
				</div>
				修改：{{fData.system}}-{{fData.module}}-{{fData.param}}: {{fData.eYear}}-{{fData.month}} 数据
			</div>

			<el-form size="small" :model="fData" ref="editForm">
				<el-form-item label="目标修改" prop="system" >
					<el-input-number v-model="fData.val" :min="0" :max="999999"></el-input-number>
				</el-form-item>
			</el-form>

			<div slot="footer" class="dialog-footer">
				<el-button size="small" @click="dlg.edit = false">取消</el-button>
				<el-button size="small" type="primary" @click="subUpd()">修改</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
import style from "@/styles/variables.scss";
import { eleImportPDF } from '@/utils/pageToPDF';
import * as echarts from 'echarts';

let pageVueData = undefined

export default {
	data() {
		return {
			tableBgColor: {
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			canEdit: false, // 是否存在修改权限
			fData: {
				curYear: '', // 当前年
				curMonth: 0, // 当前月
				curDate: '', // 当前日
				year: '',
				date: '',
				// 修改
				uid: '', 
				system: '', // 系统名
				module: '', // 模块
				param: '', // 指标
				eYear: '', // 修改相关年份
				month: '', // 相关月份
				val: '', // 目标值
			},
			data: {
				years: [], // 可选年份
				monthObj: {},
				blMon: ['a','a','a'], // 补空的
				blBing: ['a','a','a'], // 补空的

				hisObj: {
					year_month: { // 历史年月份，包含当月 2024-01-02
					},
					year: {
						monthSel: '', // 当前选择月份 2024-01-02
						months: [], // 可选月份列表 2024-01-02
						sysArr: {}, // 相关系统数据列表
						allSysName: [], // 所有系统的名（全）
						paramTot: 0, // 指标总数量
						allSysNameSels: [], // 所有系统的名（选择）
						allSysSel: false, // 是否全选
						indeteSys: false, // 是否选择部分
						sysSels: [], // 被选中的系统列表
					},
				},
			},
			dlg: { // 弹窗对话
				edit: false, // 修改
			},
		};
	}, // data
	created() {
		console.log(` system node created ... `);
		pageVueData = this;
	}, // created
	mounted() {
		console.log(` system node mounted ... `);
		this.init();
	}, // mounted
	methods: {

		init() {
			this.validAuth();
			this.initDate();
			// this.getMonthData();
			// this.getHistoryhData();
		}, // init
		/**
		 * 权限验证
		 */
		validAuth() {
			let userData = JSON.parse(sessionStorage.getItem('user'));

			for (let ind in userData.buttons) {
				let b = userData.buttons[ind];
				if (b.code === 'oa_system_report_hisedit') {
					this.canEdit = true;
					break;
				}
			}
			// this.canEdit = true;
			// userData.buttons.forEach(elem => {
			// 	if (elem.code === 'oa_system_report_hisedit') {
			// 		this.canEdit = true;
			// 	}
			// });

		}, // validAuth

		setDay () {
			const d = new Date();
			this.fData.curYear = d.getFullYear() + '';
			this.fData.curMonth = (d.getMonth() + 1);
			this.fData.curDate = d.getDate() + '';
		}, // setDay
		/**
		 * 初始化日期
		 */
		initDate() {
			console.log(` in initDate ... `);
			const that = this;
			const url = this.baseURL + this.site.sysReport.reportYears;
			let params = {};
			this.setDay();
			this.fData.year = this.fData.curYear + '';
			that.$get(url, params).then((res) => {
				console.log(` initDate bak [${url}] ... `, res);
				if (res.code === 0 && res.object && res.object.forEach) {
					if (res.object.indexOf(that.fData.curYear) === -1) {
						res.object.push(that.fData.curYear);
					}
					res.object.sort((a, b)=>{
						return parseInt(b) - parseInt(a); 
					});
					that.data.years = [ ...res.object ];
				} else {
					that.data.years = [ that.fData.curYear ];
					if (res.code !== 0) {
						that.$message.error(`request: ${url} bak error: ${res.msg}`);
					}
				}
				// that.getMonthData(); FIXME: 选完年份后处理
				that.getHistoryhData();
			});
		}, // initDate
		monTableSpan(data) {
			let row = data.row;
			let colInd = data.columnIndex;
			if (row.uuid) {
				return;
			}
			if (colInd !== 0) {
				return {
					colspan: 0,
					rowspan: 1,
				}
			} else {
				return {
					colspan: 4,
					rowspan: 1,
				}
			}

		}, // monTableSpan
		monTableCellStyle(data) {
			let row = data.row;
			let colInd = data.columnIndex;
			if (!row.uuid) {
				// 非正常数据
				if (colInd === 0) {
					return 'rs_mpl_tcl';
				} else {
					return '';
				}
			}
			if (colInd === 0) {
				return 'rs_mpl_c1';
			} else if (colInd === 2 || colInd === 3) {
				switch (row.ratSt) {
					case 1:
						return 'rs_mpl_ve';
					case 2:
						return 'rs_mpl_vu';
					case 3:
						return 'rs_mpl_vd';
				}
			}
			return '';
		}, // monTableCellStyle
		getMonthData() {
			const that = this;
			let month = this.data.hisObj[this.fData.year].conf.monthSel;
			// FIXME: 
			// console.log(` in getMonthData ... [${this.fData.year}] [${month}] `);
			const url = this.baseURL + this.site.sysReport.monthData;
			let params = {
				year: this.fData.year,
				month: month,
			};
			that.$get(url, params).then((res) => {
				console.log(` getMonthData bak [${url}] ... `, res);
				let monObj = {};
				let sSort = {};
				if (res.code === 0 && res.object && res.object.forEach) {
					res.object.forEach((d)=>{
						let sn = d.system;
						let mn = d.module;
						if (d.month + '' !== that.fData.curMonth + '') {
							// 是不同月
							d.difMon = true;
						}
						// if (!d.number || parseInt(d.number) <= 0) {
						// 	d.number = 0;
						// } else {
						// 	d.number = parseInt(d.number);
						// }
						// if (!d.change || parseInt(d.change) <= 0) {
						// 	d.change = 0;
						// } else {
						// 	d.change = parseInt(d.change);
						// }
						if (d.change > 0) {
							d.ratSt = 2;
						} else if (d.change < 0) {
							d.ratSt = 3;
						} else {
							d.ratSt = 1;
						}
						let sst = sSort[sn];
						if (!sst) {
							sst = {
								n: sn,
								pn: 1,
								number: d.number,
								change: d.change,
								mSort: {},
							};
							sSort[sn] = sst;
						} else {
							sst.pn++;
							sst.number += d.number,
							sst.change += d.change;
						}
						let mst = sst.mSort[mn];
						if (!mst) {
							mst = {
								n: mn,
								pn: 1,
								number: d.number,
								change: d.change,
								pSort: [],
							};
							sst.mSort[mn] = mst;
						} else {
							mst.pn++;
							mst.number += d.number,
							mst.change += d.change;
						}
						mst.pSort.push(d);
					});

					// res.object.forEach((d)=>{
					// 	let sn = d.system;
					// 	let mn = d.module;
					// 	if (d.month + '' !== that.fData.curMonth + '') {
					// 		// 是不同月
					// 		d.difMon = true;
					// 	}
					// 	if (!d.changeRatio || parseInt(d.changeRatio) <= 0) {
					// 		d.changeRatio = 0;
					// 	} else {
					// 		d.changeRatio = parseInt(d.changeRatio);
					// 	}
					// 	if (!d.change || parseInt(d.change) <= 0) {
					// 		d.change = 0;
					// 	} else {
					// 		d.change = parseInt(d.change);
					// 	}
					// 	if (d.change > d.changeRatio) {
					// 		// 超过之前
					// 		if (d.changeRatio === 0) {
					// 			// 没有之前的
					// 			d.rat = '+∞';
					// 			d.changeTo = `+${d.change}`;
					// 		} else {
					// 			d.rat = `+${((d.change - d.changeRatio) * 100 / d.changeRatio).toFixed(1)}%`;
					// 			d.changeTo = `+${d.change - d.changeRatio}`;
					// 		}
					// 		d.ratSt = 2;
					// 	} else if (d.change < d.changeRatio) {
					// 		// 少于之前
					// 		if (d.change <= 0) {
					// 			// 没有之前的
					// 			d.rat = '-∞';
					// 			d.changeTo = `-${d.changeRatio}`;
					// 		} else {
					// 			d.rat = `-${((d.changeRatio - d.change) * 100 / d.changeRatio).toFixed(1)}%`;
					// 			d.changeTo = `-${d.changeRatio - d.change}`;
					// 		}
					// 		d.ratSt = 3;
					// 	} else {
					// 		// 持平
					// 		d.rat = '--';
					// 		d.ratSt = 1;
					// 		d.changeTo = '0';
					// 	}
					// 	// mo.push(d);
					// 	let sst = sSort[sn];
					// 	if (!sst) {
					// 		sst = {
					// 			n: sn,
					// 			pn: 1,
					// 			change: d.change,
					// 			changeRatio: d.changeRatio,
					// 			mSort: {},
					// 		};
					// 		sSort[sn] = sst;
					// 	} else {
					// 		sst.pn++;
					// 		sst.change += d.change;
					// 		sst.changeRatio += d.changeRatio;
					// 	}
					// 	let mst = sst.mSort[mn];
					// 	if (!mst) {
					// 		mst = {
					// 			n: mn,
					// 			pn: 1,
					// 			change: d.change,
					// 			changeRatio: d.changeRatio,
					// 			pSort: [],
					// 		};
					// 		sst.mSort[mn] = mst;
					// 	} else {
					// 		mst.pn++;
					// 		mst.change += d.change;
					// 		mst.changeRatio += d.changeRatio;
					// 	}
					// 	mst.pSort.push(d);
					// });
				} else {
					if (res.code !== 0) {
						that.$message.error(`request: ${url} bak error: ${res.msg}`);
					}
				}
				let sysSort = Object.values(sSort);
				sysSort.sort((h, f)=>{
					if (f.pn === h.pn) {
						if (f.number === h.number) {
							return h.change - f.change;
						} else {
							return h.number - f.number;
						}
					} else {
						return h.pn - f.pn;
					}
				});
				let mpaConf = {};
				let pLen = 0;
				let nLen = 0;
				let cLen = 0;
				let crLen = 0;
				let eleWid = 0;
				sysSort.forEach((sd)=>{
					let mo = {};
					let mpArr = [];
					// let mpaConf = {};
					// monObj[sd.n] = mo;
					monObj[sd.n] = {
						mo: mo, // 其下模块对象集合
						mpArr: mpArr, // 其下指标列表
						mpaConf: mpaConf, // 表格相关配置
					};
					// let pLen = 0;
					// let nLen = 0;
					// let cLen = 0;
					// let crLen = 0;

					let modSort = Object.values(sd.mSort);
					modSort.sort((h, f)=>{
						if (f.pn === h.pn) {
							if (f.number === h.number) {
								return h.change - f.change;
							} else {
								return h.number - f.number;
							}
						} else {
							return h.pn - f.pn;
						}
					});
					modSort.forEach((md)=>{
						let ps = md.pSort;
						ps.sort((h, f)=>{
							if (f.number === h.number) {
								return h.change - f.change;
							} else {
								return h.number - f.number;
							}
						});
						mo[md.n] = ps;
						// console.log(` monObj modSort.md ... `, md);
						let ld = md.pSort[0];
						mpArr.push({
							param: ld.module + ':',
						});
						md.pSort.forEach((pd)=>{
							let tpd = { ...pd };
							tpd.param = pd.param + ':';
							tpd.change = `(${pd.change > 0 ? ('+' + pd.change) : pd.change})`;
							let chR = parseFloat(pd.changeRatio);
							tpd.changeRatio = `(${chR > 0 ? ('+' + chR) : chR}%)`;
							let tpLen = pd.param.length;
							let tnLen = (pd.number + '').length;
							let tcLen = (pd.change + '').length;
							let tcrLen = (chR + '').length;
							if (tpLen > pLen) {
								pLen = tpLen;
							}
							if (tnLen > nLen) {
								nLen = tnLen;
							}
							if (tcLen > cLen) {
								cLen = tcLen;
							}
							if (tcrLen > crLen) {
								crLen = tcrLen;
							}
							mpArr.push(tpd);
						});
					});
					mpaConf.pLen = pLen * 14 + 48;
					mpaConf.nLen = nLen * 7 + 24;
					mpaConf.cLen = cLen * 7 + 40;
					mpaConf.crLen = crLen * 7 + 40;
					eleWid = (mpaConf.pLen + mpaConf.nLen + mpaConf.cLen + mpaConf.crLen + 30);
					if (eleWid < 440) {
						eleWid = 440;
					}
				});

				// for (let sk in monObj) {
				// 	let so = monObj[sk];
				// 	for (let mk in so) {
				// 		let mo = so[mk];
				// 		mo.sort((h, f)=>{
				// 			if (f.change === h.change) {
				// 				return h.changeRatio - f.changeRatio;
				// 			} else {
				// 				return h.change - f.change;
				// 			}
				// 		});
				// 	}
				// }
				// let blMon = [];
				// FIXME:
				// that.data.monthObj = monObj;
				that.$set(that.data.hisObj, that.fData.year + '_' + month, monObj);
				that.$set(that.data.hisObj, that.fData.year + '_' + month + '_ew', eleWid);
				if (that.fData.year === that.fData.curYear) {
					if (month === that.fData.curMonth) {
						that.fData.date = that.fData.curDate;
					}

				}
				// console.log(` monObj ... `, monObj);
			});
		}, // getMonthData
		
		tableSpan(data) {
			let colInd = data.columnIndex;
			let row = data.row;
			if (colInd === 0) { // 模块
				return {
					colspan: 1,
					rowspan: row.mc,
				};
			}
			return {
				colspan: 1,
				rowspan: 1,
			};
		}, // tableSpan
		changeSysAllSel(data) {
			console.log(` in changeSysAllSel [${data.allSysSel}] ... `, data);
			if (data.allSysSel) {
				if (data.sysSels.length !== data.allSysNameSels.length) {
					data.sysSels = [ ...data.allSysNameSels ];
				}
			} else {
				if (data.sysSels.length !== 0) {
					data.sysSels = [];
				}
			}
		}, // changeSysAllSel
		changeSysSel(data) {
			console.log(` in changeSysSel [${JSON.stringify(data.sysSels)}] ... `, data);
			if (data.sysSels.length === data.allSysNameSels.length) {
				// 是全选
				if (!data.allSysSel) {
					data.allSysSel = true;
				}
			} else {
				if (data.allSysSel) {
					data.allSysSel = false;
				}
			}

		}, // changeSysSel
		tableCellStyle(data) {
			// console.log(` tableCellStyle ... `, data);
			let row = data.row;
			if (data.columnIndex < 2 || data.columnIndex > 13) {
				return '';
			}
			let mon = (data.columnIndex - 1) + 'c';
			if (row[mon] === 1) {
				return 'rs_ce_dc';
			}
		}, // tableCellStyle
		getHistoryhData() {
			console.log(` in getHistoryhData ... `);
			const that = this;
			const url = this.baseURL + this.site.sysReport.historyData;
			let params = {
				year: this.fData.year,
			};
			that.$get(url, params).then((res) => {
				console.log(` getHistoryhData bak [${url}] ... `, res);
				let sysObj = {};
				let allSysName = [];
				let paramTot = 0;
				let allSysNameSels = [];
				let maxMon = -1;

				let needAll = that.fData.curYear > that.fData.year ? true : false;
				if (res.code === 0 && res.object && res.object.forEach) {
					// let sysObjs = [];
					let obj = {};
					let sysArr = [];
					let cObj = {};
					res.object.forEach((d)=>{
						let sn = d.system;
						let mn = d.module;
						let sInfo = obj[sn];
						if (!sInfo) {
							sInfo = {
								nm: sn,
								so: {},
								sa: [],
								pn: 1,
								num: 0,
							};
							obj[sn] = sInfo;
							sysArr.push(sInfo);
						} else {
							sInfo.pn++;
						}
						let mInfo = sInfo.so[mn];
						if (!mInfo) {
							mInfo = {
								ma: [],
								pn: 1,
								num: 0,
							};
							sInfo.so[mn] = mInfo;
							sInfo.sa.push(mInfo);
						} else {
							mInfo.pn++;
						}
						let num = 0;
						if (needAll) {
							// 得到所有
							for (let m = 1; m <= 12; m++) {
								let mdd = d[m + ''];
								if (mdd && mdd.number) {
									num += mdd.number;
								} else {
									mdd = d['0' + m + ''];
									if (mdd && mdd.number) {
										num += mdd.number;
									}
								}
							}
						} else {
							// 当月的
							num = (d[that.fData.curMonth + ''] && d[that.fData.curMonth + ''].number) ? d[that.fData.curMonth + ''].number : ((d['0' + that.fData.curMonth + ''] && d['0' + that.fData.curMonth + ''].number) ? d['0' + that.fData.curMonth + ''].number : 0);
						}
						sInfo.num += num;
						mInfo.num += num;
						d.num = num;

						mInfo.ma.push(d);
						// 下面归并相关
						if (!cObj[sn]) {
							cObj[sn] = 1;
						} else {
							cObj[sn] += 1;
						}
						if (!cObj[sn + '_' + mn]) {
							cObj[sn + '_' + mn] = 1;
						} else {
							cObj[sn + '_' + mn] += 1;
						}
						// console.log(` cObj [${sn}] [${mn}]  [${JSON.stringify(cObj)}] ... `);
					});
					// console.log(` sysObj obj [${JSON.stringify(obj)}] ... `);
					// console.log(` sysObj cObj [${JSON.stringify(cObj)}] ... `);

					maxMon = that.fData.curYear > that.fData.year ? 12 : that.fData.curMonth;

					for (let sk in obj) {
						let so = obj[sk].so;
						// let sysList = []; // FIXME:
						for (let mk in so) {
							let ma = so[mk].ma;
							ma.forEach((md)=>{
								// let sn = md.system;
								// let mn = md.system + '_' + md.module;
								// let sc = cObj[sn];
								// if (sc) {
								// 	delete cObj[sn];
								// }
								// let mc = cObj[mn];
								// if (mc) {
								// 	delete cObj[mn];
								// }
								// md.sc = sc ? sc : 0;
								// md.mc = mc ? mc : 0;

								for (let m = 1; m <= 12; m++) {
									if (m <= maxMon) {
										let mdd = md[m + ''];
										if (!mdd) {
											mdd = md['0' + m + ''];
											if (!mdd) {
												md[m + ''] = 0;
												md[m + 'c'] = 0;
											} else {
												md[m + 'c'] = (mdd.correct + '' === '1') ? 1 : 0;
												md[m + ''] = parseInt(mdd.number);
											}
										} else {
											md[m + 'c'] = (mdd.correct + '' === '1') ? 1 : 0;
											md[m + ''] = parseInt(mdd.number);
										}
									} else {
										md[m + ''] = '-';
										md[m + 'c'] = 0;
									}
								}
								// sysList.push({ ...md }); // FIXME:
							});
						}
						// sysObj[sk] = sysList; // FIXME: 
						// allSysName.push(sk); // FIXME: 
					}

					// console.log(` sysArr ... `, sysArr);
					// 整体排序
					sysArr.sort((h, f) => {
						if (f.pn === h.pn) {
							return h.num - f.num;
						} else {
							return h.pn - f.pn;
						}
					});
					sysArr.forEach((sd)=>{
						sd.sa.sort((h, f) => {
							if (f.pn === h.pn) {
								return h.num - f.num;
							} else {
								return h.pn - f.pn;
							}
						});
						// 遍历
						let sysList = [];
						sd.sa.forEach((sd)=>{
							// console.log(` sd. sa . md ... `, md);
							sd.ma.sort((h, f)=>{
								return h.num - f.num;
							});
							sd.ma.forEach((md)=>{
								let sn = md.system;
								let mn = md.system + '_' + md.module;
								let sc = cObj[sn];
								if (sc) {
									delete cObj[sn];
								}
								let mc = cObj[mn];
								if (mc) {
									delete cObj[mn];
								}
								md.sc = sc ? sc : 0;
								md.mc = mc ? mc : 0;
								sysList.push(md);
							});
							// console.log(` sd md.ma ... `, sd.ma);
						});
						// console.log(` sd ... `, sd);
						sysObj[sd.nm] = sysList;
						allSysName.push({
							n: `${sd.nm} (${sd.pn})`,
							v: sd.nm,
						});
						paramTot += sd.pn;
						allSysNameSels.push(sd.nm);
					});

				} else {
					if (res.code !== 0) {
						that.$message.error(`request: ${url} bak error: ${res.msg}`);
					}
				}
				let months = [];
				for (let mi = 1; mi <= maxMon; mi++) {
					months.push(mi);
				}
				const yearObj = {
					conf: {
						monthSel: maxMon,
						months: months,
						sysArr: sysObj,
						allSysName: [ ...allSysName ],
						paramTot: paramTot,
						allSysNameSels: [ ...allSysNameSels ],
						allSysSel: true,
						indeteSys: false,
						sysSels: [ ...allSysNameSels ],
					},
				};
				console.log(` yearObj ['${that.fData.year}'] ... `, yearObj);
				that.$set(that.data.hisObj, that.fData.year, yearObj);
				that.getMonthData(); // 获取月份数据 2024-01-02
				// that.data.hisObj[that.fData.year] = yearObj;
			});
		}, // getHistoryhData
		changeYear() {
			// console.log(` changeYear [${this.fData.year}] ... `);
			if (this.fData.year === this.fData.curYear) {
				// 当前年
				if (this.fData.date !== this.fData.curDate) {
					// 日期不同表示过天，要重新请求
					this.setDay();
					// this.getMonthData();
					this.getHistoryhData();
				} else {
					if (!this.data.hisObj[this.fData.year]) {
						this.getHistoryhData();
					}
				}
			} else {
				if (!this.data.hisObj[this.fData.year]) {
					this.getHistoryhData();
				}
			}
		}, // changeYear
		/**
		 * 变更年中月份
		 */
		changeMonth() {
			let month = this.data.hisObj[this.fData.year].conf.monthSel;
			// console.log(` changeMonth [${this.fData.year}] [${month}] ... `);
			if (!this.data.hisObj[`${this.fData.year}_${month}`]) {
				this.getMonthData();
			}
		}, // changeMonth
		changeValue(data, mon) {
			this.fData.uid = data.uuid;
			this.fData.system = data.system; // 系统名
			this.fData.module = data.module; // 模块
			this.fData.param = data.param; // 指标
			this.fData.eYear = data.year; // 相关月份
			this.fData.month = mon; // 相关月份
			this.fData.val = data[mon]; // 目标值
			this.dlg.edit = true;
		}, // changeValue
		subUpd() {
			console.log(` in subUpd ... `);
			const that = this;
			const url = this.baseURL + this.site.sysReport.hisUpd;
			let params = {
				uuid: this.fData.uid,
				year: this.fData.eYear,
				month: this.fData.month,
				number: this.fData.val,
			};
			that.$post(url, params).then((res) => {
				console.log(` subUpd bak [${url}] ... `, res);
				if (res.code === 0) {
					that.$message.success(res.msg);
					that.getHistoryhData();
					that.dlg.edit = false;
				} else {
					that.$message.error(res.msg);
				}
			});
		}, // subUpd
		importOverviewData() {
			console.log(` importOverviewData ... `);
			let tarEle = document.getElementById('rep_sys_cont');
			eleImportPDF(tarEle, '系统报表统计_' + this.$moment(new Date()).format("YYYY-MM-DD"));
		}, // importOverviewData
		// 柱状图相关
		
		baseZhuConfig(tit, chartDom, oData) {
			// console.log(` baseZhuConfig [${tit}] ... `, oData);

			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
			const posList = [
				'left',
				'right',
				'top',
				'bottom',
				'inside',
				'insideTop',
				'insideLeft',
				'insideRight',
				'insideBottom',
				'insideTopLeft',
				'insideTopRight',
				'insideBottomLeft',
				'insideBottomRight'
			];
			app.configParameters = {
				rotate: {
					min: -90,
					max: 90
				},
				align: {
					options: {
						left: 'left',
						center: 'center',
						right: 'right'
					}
				},
				verticalAlign: {
					options: {
						top: 'top',
						middle: 'middle',
						bottom: 'bottom'
					}
				},
				position: {
					options: posList.reduce(function (map, pos) {
						map[pos] = pos;
						return map;
					}, {})
				},
				distance: {
					min: 0,
					max: 100
				}
			};
			app.config = {
				rotate: 81,
				align: 'left',
				verticalAlign: 'middle',
				position: 'insideBottom',
				distance: 15,
			};
			const labelOption = {
				show: true,
				position: app.config.position,
				distance: app.config.distance,
				align: app.config.align,
				verticalAlign: app.config.verticalAlign,
				rotate: app.config.rotate,
				// formatter: '{c}  {name|{a}}',
				formatter: '{c}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};
			
			oData.series.forEach((e)=>{
				e.type = 'bar';
				e.label = labelOption;
				e.barWidth = '36px';
				e.emphasis = {
					focus: 'series'
				};
			});

			option = {
				title: {
					left: '16px',
					text: tit,
				},
				color: ['#5470c6','#91cc75','#fac858','#ee6666','#73c0de','#3ba272','#fc8452','#9a60b4','#ea7ccc'],
				tooltip: {
					trigger: 'axis',
					axisPointer: {
						type: 'shadow'
					}
				},
				// legend: { // 只有单一指标，不显示
				// 	x: 'center',
				// 	y: '32px',
				// 	data: oData.legend,
				// },
				grid: {
					top: '64px',
					bottom: '110px',
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						// dataView: { show: true, readOnly: false },
						magicType: { show: true, type: ['line', 'bar'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},
				xAxis: [
					{
						type: 'category',
						// axisTick: { show: false },
						data: ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月'],
						datasetIndex: 1,
					}
				],
				yAxis: [
					{
						type: 'value'
					}
				],
				series: oData.series,
			};

			option && myChart.setOption(option);
		}, // baseZhuConfig
		showZhu(data) {
			// console.log(` in showZhu `, data);
			const id = 'ztu_' + data.uuid;
			let tit = `${data.system}--${data.module}--${data.param}`;
			let sData = [];
			for (let i = 1; i <= 12; i++) {
				sData.push((data[i + ''] === '-') ? 0 : data[i + '']);
			}
			const eData = {
				series: [{
					name: tit,
					// data: [ data['1'], data['2'], data['3'], data['4'], data['5'], data['6'], data['7'], data['8'], data['9'], data['10'], data['11'], data['12'], ],
					data: sData,
				}],
				legend: [ tit ],
			};
			const chartDom = document.getElementById(id);
			// console.log(` chartDom 1 zhu [${id}] ... `, chartDom);
			// let oData = { ...this.data.shenpi_w };
			this.baseZhuConfig(tit, chartDom, eData);
		}, // showZhu

		baseBingConfig(tit, chartDom, oData) {
			// console.log(` baseBingConfig [${tit}] ... `, oData);

			var myChart = echarts.init(chartDom);
			var option;
			var app = {};
			const posList = [
				'left',
				'right',
				'top',
				'bottom',
				'inside',
				'insideTop',
				'insideLeft',
				'insideRight',
				'insideBottom',
				'insideTopLeft',
				'insideTopRight',
				'insideBottomLeft',
				'insideBottomRight'
			];
			app.configParameters = {
				rotate: {
					min: -90,
					max: 90
				},
				align: {
					options: {
						left: 'left',
						center: 'center',
						right: 'right'
					}
				},
				verticalAlign: {
					options: {
						top: 'top',
						middle: 'middle',
						bottom: 'bottom'
					}
				},
				position: {
					options: posList.reduce(function (map, pos) {
						map[pos] = pos;
						return map;
					}, {})
				},
				distance: {
					min: 0,
					max: 100
				}
			};
			app.config = {
				// rotate: 81,
				align: 'left',
				verticalAlign: 'middle',
				position: 'insideBottom',
				distance: 15,
			};
			const labelOption = {
				show: true,
				position: app.config.position,
				distance: app.config.distance,
				align: app.config.align,
				verticalAlign: app.config.verticalAlign,
				rotate: app.config.rotate,
				// formatter: '{c}  {name|{a}}',
				formatter: '{name|{b}}: {c}',
				fontSize: 16,
				rich: {
					name: {}
				}
			};
			
			oData.series.forEach((e)=>{
				e.type = 'pie';
				e.label = labelOption;
				e.radius = '100px',
				e.center = [ '56%', '240px' ];
				e.emphasis = {
					itemStyle: {
						shadowBlur: 10,
						shadowOffsetX: 0,
						shadowColor: 'rgba(0, 0, 0, 0.5)'
					}
				};
			});

			option = {
				title: {
					// left: '8px',
					left: 'center',
					text: tit,
				},
				color: ['#5470c6','#91cc75','#fac858','#ee6666','#73c0de','#3ba272','#fc8452','#9a60b4','#ea7ccc'],
				tooltip: {
					trigger: 'item',
					axisPointer: {
						type: 'shadow'
					}
				},
				legend: {
					orient: 'vertical',
					x: '8px',
					y: '48px',
					data: oData.legend,
				},
				grid: {
					top: '64px',
					bottom: '110px',
				},
				toolbox: {
					show: true,
					orient: 'vertical',
					left: 'right',
					top: 'center',
					feature: {
						mark: { show: true },
						// dataView: { show: true, readOnly: false },
						// magicType: { show: true, type: ['line', 'bar'] },
						restore: { show: true },
						saveAsImage: { show: true }
					}
				},

				series: oData.series,
			};

			option && myChart.setOption(option);
		}, // baseBingConfig
		showBing(data) {
			// console.log(` in showBing `, data);
			const id = 'btu_' + data.uuid;
			let tit = `${data.system}--${data.module}--${data.param}`;
			let sData = [];
			let legNs = [];
			for (let i = 1; i <= 12; i++) {
				sData.push({
					value: (data[i + ''] === '-') ? 0 : data[i + ''],
					name: i + '月',
				});
				legNs.push(i + '月');
			}
			const eData = {
				series: [{
					name: tit,
					data: sData,
				}],
				// legend: [ tit ],
				legend: legNs,
			};
			const chartDom = document.getElementById(id);
			// console.log(` chartDom 2 bing [${id}] ... `, chartDom);
			// let oData = { ...this.data.shenpi_w };
			this.baseBingConfig(tit, chartDom, eData);
		}, // showBing

	}, // methods
	filters: {
		readyZhu(data) {
			// console.log(` filters readyZhu ... `, data);
			setTimeout(()=>{
				pageVueData.showZhu(data);
			}, 1);
			return '';
			// return  '-z-' + data.uuid + '-t-';
		}, // readyZhu
		readyBing(data) {
			// console.log(` filters readyBing ... `, data);
			setTimeout(()=>{
				pageVueData.showBing(data);
			}, 1);
			return '';
			// return  '-b-' + data.uuid + '-t-';
		}, // readyBing
	}, // filters
};
</script>

<style lang="scss" scoped>
#rep_sys {
	padding: 8px;
	.rs_tit {
		padding: 8px;
		display: flex;
		background-color: #fff;
		.rs_t_months {
			margin-left: 16px;
		}
		.rs_t_blank {
			flex: auto;
		}
	}
	.rs_cont {
		// background-color: rgba(88, 115, 254, 0.04);
		.rs_c_mon {
			padding: 8px;
			margin-top: 12px;
			background-color: #fff;
			.rs_cm_eles {
				width: 100%;
				display: flex;
				flex-wrap: wrap;
				.rs_cm_base {
					margin: 6px;
					// min-width: 440px;
					flex: 1;
					.rs_cm_ele {
						width: 100%;
						height: 100%;
						padding: 12px;
						border: 1px solid #DCDFE6;
						border-radius: 8px;
						.rs_cme_tit {
							margin: 16px auto 6px;
							font-weight: bold;
							text-align: center;
						}
						.rs_cmme_ms {
							padding: 8px;

							.rs_cmme_ps {
								padding: 4px 0 4px 16px;

							}
						}
					}
					.rs_cm_ele_b {
						// margin: 6px;
						// min-width: 360px;
						// flex: 1;
						width: 100%;
						height: 12px;
					}
				}
			}
		}
		.rs_c_yea {
			padding: 8px;
			margin-top: 12px;
			background-color: #fff;
			.rs_cy_table {
				margin-bottom: 16px;
				.rs_cyt_tit {
					font-weight: bold;
					padding: 8px 0 4px;
				}
				.rs_ct_cli {
					width: 100%;
					height: 100%;
					cursor: pointer;
				}
			}
			.rs_cyt_ztu {
				.rs_cyt_zele {
					margin: 16px 0 8px;
					width: 100%;
					height: 360px;
				}
			}
			.rs_cyt_btu {
				width: 100%;
				display: flex;
				flex-wrap: wrap;
				.rs_cyt_bele {
					margin: 6px 6px;
					min-width: 440px;
					height: 400px;
					flex: 1;
				}
				.rs_cyt_bele_b {
					min-width: 440px;
					height: 1px;
					flex: 1;
				}
			}
		}
		.el-divider--horizontal {
			margin: 6px auto 12px;
		}
	}
}
</style>
<style lang="scss">
#rep_sys {
	.rs_c_mon {
		.el-table {
			border-color: transparent !important;
			tr {
				border-bottom-color: transparent !important;
			}
			.el-table__cell {
				padding: 4px 0;
				border-bottom: 0px solid transparent !important;
			}
			.cell {
				padding: 0;
			}
			.rs_mpl_tcl {
				padding-top: 8px !important;
			}
			.rs_mpl_c1 {
				padding-left: 24px;
			}
			.rs_mpl_vu {
				color: #67C23A;
			}
			.rs_mpl_vd {
				color: #F56C6C;
			}
			.rs_mpl_ve {
				color: #909399;
			}
		}
		.el-table::before, .el-table--group::after, .el-table--border::after {
			content: "";
			position: absolute;
			background-color: transparent !important;
		}
	}
	.rs_c_yea {
		.rs_cy_gcl {
			display: inline-block;
			border-right: 1px solid #66ced3;
			.el-checkbox-button:first-child {
				.el-checkbox-button__inner {
					// color: red !important;
					border-top-left-radius: 4px;
					border-top-right-radius: 0;
					border-bottom-left-radius: 4px;
					border-bottom-right-radius: 0;
				}
			}
		}
		.rs_cy_gcr {
			display: inline-block;
			.el-checkbox-button:first-child {
				.el-checkbox-button__inner {
					// color: blue !important;
					border-top-left-radius: 0;
					border-top-right-radius: 0;
					border-bottom-left-radius: 0;
					border-bottom-right-radius: 0;
				}
			}
			.el-checkbox-button:last-child {
				.el-checkbox-button__inner {
					// color: green !important;
					border-top-left-radius: 0;
					border-top-right-radius: 4px;
					border-bottom-left-radius: 0;
					border-bottom-right-radius: 4px;
				}
			}

		}
		.el-table {
			.rs_ce_dc {
				color: #E6A23C;
			}
		}
	}
	.el-dialog {
		.el-dialog__header {
			color: #ffffff !important;
			.title_icon {
				display: inline-block;
			}
		}
	}
}
</style>