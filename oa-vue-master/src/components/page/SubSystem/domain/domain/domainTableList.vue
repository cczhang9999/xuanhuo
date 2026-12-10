<template>
	<!-- 域名解析/解析操作 -->
	<div id="sub_domain_ddtl">
		<div class="sub_domain_header">
			<el-row style="height: 32px;">
				<!-- 项目列表 -->
				<el-tabs v-model="sels.sproj" @tab-click="selectProject">
					<el-tab-pane v-for="proj in list.projs" :label="proj.name" :name="proj.id + ''" :key="proj.id">{{proj.name}}</el-tab-pane>
				</el-tabs>
			</el-row>
			<el-row style="padding-right: 32px; position: relative;" :style="{height: (show.allTag ? 'auto' : '32px')}">
				<!-- 标签列表 -->
				<el-checkbox-group v-model="sels.stags" size="small" @change="selectTag">
					<el-checkbox-button v-for="tag in list.tags" :label="tag.id" :key="tag.id">{{tag.name}}{{tag.id ? ('（'+tag.domain_count+'）') : ''}}</el-checkbox-button>
				</el-checkbox-group>
				<div style="top: 6px;right: 6px;width: 24px;height: 24px;position: absolute;" @click="changeShow('allTag')">
					<i v-show="!show.allTag" class="el-icon-arrow-down"></i>
					<i v-show="show.allTag" class="el-icon-arrow-up"></i>
				</div>
			</el-row>
			<el-row class="">
				<!-- 其他选项 -->
				<el-row class=""><!-- 1行3组 -->
					<el-col :span="8">
						<el-input v-model="temp.domainCont" :placeholder="sels.domainSearType === 'name' ? '精确搜索域名' : '模糊搜索域名'"  @keyup.enter.native="changeSels('domainCont')" @clear="changeSels('domainCont')" clearable>
							<el-select v-model="sels.domainSearType" style="width:120px" slot="prepend">
								<el-option label="精确搜索" value="name"></el-option>
								<el-option label="模糊搜索" value="name__icontains"></el-option>
							</el-select>
							<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('domainCont')"></el-button>
						</el-input>
					</el-col>
					<el-col :span="8">
						<el-input v-model="temp.recordCont" :placeholder="sels.recordSearType === 'records__value' ? '精确搜索解析记录' : '模糊搜索解析记录'" @keyup.enter.native="changeSels('recordCont')" @clear="changeSels('recordCont')" clearable>
							<el-select v-model="sels.recordSearType" style="width:148px" slot="prepend">
								<el-option label="精确解析搜索" value="records__value"></el-option>
								<el-option label="模糊解析搜索" value="records__value__icontains"></el-option>
							</el-select>
							<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('recordCont')"></el-button>
						</el-input>
					</el-col>
					<el-col :span="8">
						<el-input v-model="temp.remarkCont" placeholder="搜索备注"  @keyup.enter.native="changeSels('remarkCont')" @clear="changeSels('remarkCont')" clearable>
							<label style="width:64px;font-weight:400;" slot="prepend">备注</label>
							<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('remarkCont')"></el-button>
						</el-input>
					</el-col>
				</el-row>
				<el-row class=""><!-- 2行2组 -->
					<el-col :span="7">
						<el-input v-model="temp.nsCont" placeholder="搜索NS"  @keyup.enter.native="changeSels('nsCont')" @clear="changeSels('nsCont')" clearable>
							<label style="width:64px;font-weight:400;" slot="prepend">NS</label>
							<el-button style="width:34px" slot="append" icon="el-icon-search" @click="changeSels('nsCont')"></el-button>
						</el-input>
					</el-col>
					<el-col :span="4">
						<el-select v-model="sels.nsSearType" placeholder="筛选NS" @change="changeSelect" clearable>
							<el-option label="全部" value="s_name_servers"></el-option>
							<el-option label="空" value="s_name_servers__isnull"></el-option>
							<el-option label="非空" value="s_name_servers__not_isnull"></el-option>
						</el-select>
					</el-col>
					<el-col :span="10">
						<el-select v-model="sels.dnsId" style="min-width: 70%;" placeholder="筛选实例id" @change="changeSelect" filterable clearable>
							<el-option v-for="dns in list.dnsInstances" :label="dns.instance_id" :value="dns.id + ''" :key="dns.id"></el-option>
						</el-select>
					</el-col>
				</el-row>
				<el-row class=""><!-- 3行8组 -->
					<el-col :span="3">
						<el-select v-model="sels.hgroupId" placeholder="筛选托管分组" @change="changeSelect" filterable clearable>
							<el-option label="空" value='isnull'></el-option>
							<el-option v-for="hgroup in list.hgroups" :label="hgroup.group_name" :value="hgroup.id + ''" :key="hgroup.id"></el-option>
						</el-select>
					</el-col>
					<el-col :span="3">
						<el-select v-model="sels.hoster" placeholder="筛选托管商" @change="changeSelect" clearable>
							<el-option label="空" value='isnull'></el-option>
							<el-option label="非空" value='notnull'></el-option>
							<el-option label="dns.com" value='dns.com'></el-option>
							<el-option label="aliyun" value='aliyun'></el-option>
							<el-option label="云盾" value='云盾'></el-option>
							<el-option label="route53" value='route53'></el-option>
							<el-option label="自建" value='自建'></el-option>
							<el-option label="GCP" value='gcp'></el-option>
						</el-select>
					</el-col>
					<el-col :span="3">
						<el-select v-model="sels.supplier" placeholder="筛选供应商" @change="changeSelect" clearable>
							<el-option label="空" value='isnull'></el-option>
							<el-option label="非空" value='notnull'></el-option>
							<el-option label="godaddy" value='godaddy'></el-option>
							<el-option label="aliyun" value='aliyun'></el-option>
							<el-option label="name" value='name'></el-option>
							<el-option label="namecheap" value='namecheap'></el-option>
						</el-select>
					</el-col>
					<el-col :span="3">
						<el-select v-model="sels.hosterAcc" placeholder="筛选托管商账号" @change="changeSelect" filterable clearable>
							<el-option v-for="hoster in list.hosters" :label="hoster.account" :value="hoster.id + ''" :key="hoster.id"></el-option>
						</el-select>
					</el-col>
					<el-col :span="3">
						<el-select v-model="sels.supplierAcc" placeholder="筛选供应商账号" @change="changeSelect" filterable clearable>
							<el-option v-for="supplier in list.suppliers" :label="supplier.account" :value="supplier.id + ''" :key="supplier.id"></el-option>
						</el-select>
					</el-col>
					<el-col :span="3">
						<el-select v-model="sels.useState" placeholder="筛选使用状态" @change="changeSelect" clearable>
							<el-option label="未使用" value='1'></el-option>
							<el-option label="使用中" value='2'></el-option>
							<el-option label="已下线" value='3'></el-option>
						</el-select>
					</el-col>
					<el-col :span="3">
						<el-select v-model="sels.whiteLock" placeholder="筛选白名单" @change="changeSelect" clearable>
							<el-option label="空" value='isnull'></el-option>
							<el-option label="未锁定白名单" value='0'></el-option>
							<el-option label="已锁定白名单" value='1'></el-option>
						</el-select>
					</el-col>
					<el-col :span="3">
						<el-select v-model="sels.expire" placeholder="筛选过期状态" @change="changeSelect" clearable>
							<el-option label="未过期" value='0'></el-option>
							<el-option label="已过期" value='1'></el-option>
							<el-option label="无过期" value='2'></el-option>
						</el-select>
					</el-col>
				</el-row>
			</el-row>
		</div>
		<div class="sub_domain_list">
			<el-row style=""><!-- 按钮部分 -->
				<el-popover ref="popBatchSearch" placement="bottom" width="400" trigger="click">
					<div>
						<el-input style="width: 100%" type="textarea" v-model="temp.batchSearch" :autosize="{ minRows: 10 }" placeholder="换行搜索多个域名" clearable></el-input>
						<el-button style="margin-top: 16px;width: 100%" @click="changeBatchSearch()">搜 索</el-button>
					</div>
					<el-button type="primary" size="mini" plain slot="reference">批量搜索</el-button>
				</el-popover>
				<el-button type="primary" size="mini" plain @click="showBatchRemark">批量添加备注</el-button>
				<el-dropdown trigger="click" @command="(val)=>{subDistTag('add', val)}" @visible-change="changeDistTag('addDistTag')">
					<el-button type="primary" size="mini" plain>分配标签<i class="el-icon-arrow-down el-icon--right"></i></el-button>
					<el-dropdown-menu class="domain_dropdown" slot="dropdown">
						<el-input style="margin: 6px; width: calc(100% - 12px);" v-model="sels.addDistTag" @keyup.native="changeDistTag('addDistTag')" @change="changeDistTag('addDistTag')" clearable></el-input>
						<template v-for="(tag, tInd) in list.distTags">
							<el-dropdown-item :command="tag.id" :key="tInd">{{tag.name}}</el-dropdown-item>
						</template>
					</el-dropdown-menu>
				</el-dropdown>
				<el-dropdown trigger="click" @command="(val)=>{subDistTag('dec', val)}" @visible-change="changeDistTag('decDistTag')">
					<el-button type="primary" size="mini" plain>移除标签<i class="el-icon-arrow-down el-icon--right"></i></el-button>
					<el-dropdown-menu class="domain_dropdown" slot="dropdown">
						<el-input style="margin: 6px; width: calc(100% - 12px);" v-model="sels.decDistTag" @keyup.native="changeDistTag('decDistTag')" @change="changeDistTag('decDistTag')" clearable></el-input>
						<template v-for="(tag, tInd) in list.distTags">
							<el-dropdown-item :command="tag.id" :key="tInd">{{tag.name}}</el-dropdown-item>
						</template>
					</el-dropdown-menu>
				</el-dropdown>
				<el-dropdown trigger="click" @command="subDistHGroup" @visible-change="changeDistHGroup">
					<el-button type="primary" size="mini" plain>修改分组<i class="el-icon-arrow-down el-icon--right"></i></el-button>
					<el-dropdown-menu class="domain_dropdown" slot="dropdown">
						<el-input style="margin: 6px; width: calc(100% - 12px);" v-model="sels.distHGroup" @keyup.native="changeDistHGroup" @change="changeDistHGroup" clearable></el-input>
						<template v-for="(hgroup, hgInd) in list.distHGroups">
							<el-dropdown-item :command="hgroup.id + ''" :key="hgInd">{{hgroup.group_name}}</el-dropdown-item>
						</template>
					</el-dropdown-menu>
				</el-dropdown>
				<el-button type="primary" size="mini" plain @click="openOffline">域名下线</el-button>
				<el-button type="primary" size="mini" :loading="loading.domainCheck" plain @click="domainCheck">域名检测</el-button>
				<el-button type="primary" size="mini" :loading="loading.nsCheck" plain @click="nsCheck">NS检测</el-button>
				<el-dropdown trigger="click" @command="whiteLock">
					<el-button type="primary" size="mini" plain>白名单操作<i class="el-icon-arrow-down el-icon--right"></i></el-button>
					<el-dropdown-menu class="domain_dropdown" slot="dropdown">
						<el-dropdown-item :command="1">锁定白名单</el-dropdown-item>
						<el-dropdown-item :command="0">解锁白名单</el-dropdown-item>
					</el-dropdown-menu>
				</el-dropdown>
				<el-button type="primary" size="mini" plain @click="syncRecord">同步解析</el-button>
				<el-popover ref="popRecordFile" placement="top" width="240" v-model="show.recordFile">
					<p>如未勾选，将导出全部，确定继续？</p>
					<div style="text-align: right; margin: 0">
						<el-button size="mini" type="text" @click="show.recordFile = false">取消</el-button>
						<el-button type="primary" size="mini" :loading="loading.recordFile" @click="getRecordFile">确定</el-button>
					</div>
					<el-button type="primary" size="mini" plain slot="reference" :loading="loading.recordFile">导出解析</el-button>
				</el-popover>
				<el-button type="primary" size="mini" plain :loading="loading.domainFile" @click="getDomainFile">导出域名</el-button>
			</el-row>
			<el-table v-loading="loading.list" :data="list.datas" stripe border :header-cell-style="tableBgColor" size="medium" @selection-change="changeSelection"><!-- 数据表部分 -->
				<el-table-column type="selection" width="55" align="center"></el-table-column>
				<el-table-column label="项目" align="center" >
					<template slot-scope="scope">
						<span v-for="(dProj, dpInd) in scope.row.projects" class="font-cyan" :key="dpInd">{{dProj}}</span>
					</template>
				</el-table-column>
				<el-table-column prop="name" label="域名" align="center" >
					<template slot-scope="scope">
						<el-tag v-if="scope.row.h_state === 0" type="success" size="mini">正常</el-tag>
						<el-tag v-else-if="scope.row.h_state === 2" type="warning" size="mini">暂停</el-tag>
						<el-tag v-else-if="scope.row.h_state === 3" type="danger" size="mini">管理暂停</el-tag>
						<el-tag v-else-if="scope.row.h_state === 4" type="info" size="mini">待接入</el-tag>
						<span>{{scope.row.name}}</span>
						<div :style="{fontSize: '11px', color: '#8a8a8a'}">{{scope.row.description}}</div>
					</template>
				</el-table-column>
				<el-table-column label="NS记录" align="center" >
					<template slot-scope="scope">
						<div v-for="(dsName, dsnInd) in scope.row.s_name_servers" style="text-align:left" :key="dsnInd">{{dsName}}</div>
					</template>
				</el-table-column>
				<el-table-column label="标签" align="center" >
					<template slot-scope="scope">
						<el-tag v-for="(dTag, dtInd) in scope.row.tags" effect="plain" class="font-cyan" size="mini" :key="dtInd">{{dTag}}</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="h_group" label="托管商分组" align="center" ></el-table-column>
				<el-table-column prop="hoster" label="托管商" align="center" >
					<template slot-scope="scope">
						<template v-if="scope.row.hoster_account">
							<img v-if="scope.row.hoster === 'dns.com'" :src="data.pngDns" alt="dns" width="50px"/>
							<img v-else-if="scope.row.hoster === 'aliyun'" :src="data.pngAly" alt="aliyun" width="50px"/>
							<img v-else-if="scope.row.hoster === 'godaddy'" :src="data.pngGodaddy" alt="godaddy" width="50px"/>
							<img v-else-if="scope.row.hoster === '云盾'" :src="data.pngYundun" alt="云盾" width="50px"/>
							<img v-else-if="scope.row.hoster === 'route53'" :src="data.pngRoute53" alt="route53" width="50px"/>
							<el-tooltip class="item" effect="dark" :content="scope.row.hoster_account" placement="top">
								<div>{{scope.row.hoster_account}}</div>
							</el-tooltip>
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="instance" label="实例ID" align="center" ></el-table-column>
				<el-table-column prop="supplier" label="供应商" align="center" >
					<template slot-scope="scope">
						<template v-if="scope.row.hoster_account">
							<img v-if="scope.row.supplier === 'dns.com'" :src="data.pngDns" alt="dns" width="50px"/>
							<img v-else-if="scope.row.supplier === 'aliyun'" :src="data.pngAly" alt="aliyun" width="50px"/>
							<img v-else-if="scope.row.supplier === 'godaddy'" :src="data.pngGodaddy" alt="godaddy" width="50px"/>
							<img v-else-if="scope.row.supplier === '云盾'" :src="data.pngYundun" alt="云盾" width="50px"/>
							<img v-else-if="scope.row.supplier === 'route53'" :src="data.pngRoute53" alt="route53" width="50px"/>
							<el-tooltip class="item" effect="dark" :content="scope.row.hoster_account" placement="top">
								<div>{{scope.row.supplier_account}}</div>
							</el-tooltip>
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="s_expire_at" label="到期时间" align="center" >
					<template slot-scope="scope">
						<template v-if="scope.row.s_expire_at">
							<span>{{scope.row.s_expire_at}}</span>
							(<span :style="{color: tableDayColor(scope.row.s_expire_at)}">{{tableDay(scope.row.s_expire_at)}}天</span>)
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="use_state" label="使用状态" align="center" >
					<template slot-scope="scope">
						<el-tag v-if="scope.row.use_state === 1" size="mini">未使用</el-tag>
						<el-tag v-if="scope.row.use_state === 2" type="success" size="mini">使用中</el-tag>
						<el-tag v-if="scope.row.use_state === 3"  type="info" size="mini">已下线</el-tag>
					</template>
				</el-table-column>
				<el-table-column prop="supplier" label="状态" align="center" >
					<template slot-scope="scope">
						<template v-if="scope.row.white_lock">
							<el-tooltip class="item" effect="dark" content="白名单未锁定" placement="top">
								<cus-svg class="col_svg" :url="data.svgs.whiteLock" color="#acb0ac" ></cus-svg>
							</el-tooltip>
						</template>
						<template v-else>
							<el-tooltip class="item" effect="dark" content="白名单锁定" placement="top">
								<cus-svg class="col_svg" :url="data.svgs.whiteUnlock" color="#eb2f96" ></cus-svg>
							</el-tooltip>
						</template>
						<template v-if="scope.row.h_userlock === 0">
							<el-tooltip class="item" effect="dark" content="用户锁定正常" placement="top">
								<cus-svg class="col_svg" :url="data.svgs.userUnkock" color="#29a93f" ></cus-svg>
							</el-tooltip>
						</template>
						<template v-else>
							<el-tooltip class="item" effect="dark" content="用户锁定" placement="top">
								<cus-svg class="col_svg" :url="data.svgs.userLock" color="#eb2f96" ></cus-svg>
							</el-tooltip>
						</template>
						<template v-if="scope.row.h_adminlock === 0">
							<el-tooltip class="item" effect="dark" content="管理员锁定正常" placement="top">
								<cus-svg class="col_svg" :url="data.svgs.adminUnkock" color="#29a93f" ></cus-svg>
							</el-tooltip>
						</template>
						<template v-else>
							<el-tooltip class="item" effect="dark" content="管理员锁定" placement="top">
								<cus-svg class="col_svg" :url="data.svgs.adminLock" color="#eb2f96" ></cus-svg>
							</el-tooltip>
						</template>
					</template>
				</el-table-column>
				<el-table-column prop="" label="操作" align="center" >
					<template slot-scope="scope">
						<el-button effect="plain" size="mini" @click="readyResolution(scope.row)">解析</el-button>
						<el-button effect="plain" size="mini" @click="readyToRemark(scope.row)">备注</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="sub_domain_pagination">
				<el-pagination background @size-change="changePaginationSize" @current-change="changePaginationPage" :page-sizes="pagination.pageSizes" :page-size="pagination.size" :current-page="pagination.page" layout="total, sizes, prev, pager, next, jumper" :total="pagination.total"></el-pagination>
			</div>
			<div class="sub_domain_pagination_placeholder"></div>
		</div>
		<!-- 弹层相关 -->
		<template>
			<el-dialog title="批量备注" class="domain_dialog" :visible.sync="show.batchRemark">
				<el-radio-group v-model="formData.batchRemark.type" @change="changeBatchRemark">
					<el-radio :label="1">相同备注</el-radio>
					<el-radio :label="2">不同备注</el-radio>
				</el-radio-group>
				<el-input type="textarea" :rows="12" :placeholder="formData.batchRemark.pholder" v-model="formData.batchRemark.remark"></el-input>
				<div slot="footer" class="dialog-footer">
					<el-button @click="show.batchRemark = false">取 消</el-button>
					<el-button type="primary" @click="readyBatchRemark">确 定</el-button>
				</div>
			</el-dialog>
			<el-dialog title="确定要下线选中的域名吗？" :visible.sync="show.offline" width="640px">
				<div>
					<div>1.将域名从DNS托管商中删除</div>
					<div>2.将域名从CDN系统中删除（incapsula和vs除外）</div>
					<div>3.将域名从WAF系统中删除</div>
					<div>注：在托管商与注册商都是阿里的情况下，删除除（* @ www）之外的解析</div>
				</div>
				<span slot="footer" class="dialog-footer">
					<el-button @click="show.offline = false">取 消</el-button>
					<el-button type="primary" @click="subOffline">确定下线</el-button>
				</span>
			</el-dialog>
			<el-dialog :title="'修改'+formData.changeRemark.name+'备注'" class="domain_dialog" :visible.sync="show.changeRemark">
				<el-input type="textarea" :rows="2" placeholder="输入备注" v-model="formData.changeRemark.remark"></el-input>
				<div slot="footer" class="dialog-footer">
					<el-button @click="show.changeRemark = false">取 消</el-button>
					<el-button type="primary" @click="subToRemark">确 定</el-button>
				</div>
			</el-dialog>
		</template>
		<template v-if="drawer.records.domain">
			<el-drawer :title="'域名解析:'+drawer.records.domain.name" :visible.sync="show.drawer" size="75%" :modal="false"><!-- 暂时存在嵌套遮罩问题，不能有遮罩 -->
				<domain-records :domainId="drawer.records.domain.id" :domainName="drawer.records.domain.name" @compreEvent="upCompreEvent"></domain-records>
			</el-drawer>
		</template>
	</div>
</template>

<script>
// 页面样式及图片相关
import style from "@/styles/variables.scss";
import png_aly from "@/assets/domain/aly.png";
import png_dns from "@/assets/domain/dns.png";
import png_godaddy from "@/assets/domain/godaddy.png";
import png_route53 from "@/assets/domain/route53.png";
import png_yundun from "@/assets/domain/yundun.png";
// 动态图片
import svgs from './../svgs';
import CusSvg from "@/components/Svg";

// 子系统模块
import { subReq, subWS, domainWs} from "./../subReqDomain"; // 通用请求模块
import DomainRecords from "./domainTableList/records";
// import tempdata from "./../tempdata";

const pageName = '域名解析/解析操作';
const pagePath = 'domain/domainTableList';

export default {
	name: 'DomainDomaintablelist',
	menuName: pageName, // 用于功能页菜单显示控制
	menuPath: pagePath, // 用于功能页菜单显示控制
	components: {CusSvg, DomainRecords},
	data() {
		return {
			tableBgColor: { // 通用列表样式
				background: style.black,
				color: style.white,
				fontWeight: 400,
			},
			pageName: pageName,
			temp: { // 对应sels的临时内容
				domainCont: '',
				recordCont: '',
				remarkCont: '',
				nsCont: '',
				batchSearch: '',
			},
			sels: { // TODO: 选项数据
				sproj: '', // 选择的项目
				stags: [], // 选择的标签
				domainSearType: 'name', // 域名搜索类型：name，精确；name__icontains，模糊；
				domainCont: '', // 域名搜索内容
				recordSearType: 'records__value', // 解析搜索类型：records__value，精确解析；records__value__icontains，模糊解析
				recordCont: '', // 解析搜索内容
				remarkCont: '', // 备注内容
				nsCont: '', // ns内容
				nsSearType: '', 
				dnsId: '', // 实例ID
				hgroupId: '', // 托管分组
				hoster: '', // 托管商
				supplier: '', // 供应商
				hosterAcc: '', // 托管商账号
				supplierAcc: '', // 供应商账号
				batchSearch: '', // 批量搜索内容
				addDistTag: '', // 增加分配标签
				decDistTag: '', // 减少分配标签
				distHGroup: '', // 分配分组
			},
			formData: {
				batchRemark: { // 批量备注
					type: 1, // 相同备注，不同备注
					remark: '', // 备注内容
					pholder: '', // 
					pholder1: '示例：\n 备注... \n提示：\n · 相同备注无需填写域名 \n · 添加备注前，请先勾选对应的域名',
					pholder2: '一行一条备注，内容用“空格”分隔，\n示例：\n dns1.com 备注1 \n dns2.com 备注2 \n dns3.com 备注3 \n提示：\n · 无需勾选域名 \n · 填写顺序：域名 备注',
				},
				selections: [], // 表单勾选列表
				selectionNames: [], // 表单勾选列表
				selHGroupId: '', // 勾选数据通用托管商分组
				changeRemark: {
					id: '', // 指定修改数据id
					name: '', // 数据名
					remark: '', // 修改备注
				}
			},
			pagination: { // 列表分页
				size: 10,
				page: 1,
				total: 0,
				pageSizes: ['10', '20', '50', '100', '500', '1000'],
			},
			data: { // 页面独立对象数据
				showAllProjs: false, // 是否显示所有项目
				pngAly: png_aly,
				pngDns: png_dns,
				pngGodaddy: png_godaddy,
				pngRoute53: png_route53,
				pngYundun: png_yundun,
				svgs: svgs,
			},
			list: { // 页面列表数据
				projs: [], // 项目列表
				tags: [], // 标签列表
				distTags: [], // 分配标签列表 2022-03-17
				dnsInstances: [], // dns实例列表
				hgroups: [], // 托管分组列表
				distHGroups: [], // 分配分组列表 2022-03-17
				hosters: [], // 托管商账号列表
				suppliers: [], // 供应商账号列表
				datas: [], // 主数据列表
			},
			show: {
				allTag: false, // 显示完全标签
				batchRemark: false, // 批量备注操作
				offline: false, // 域名下线
				recordFile: false, // 导出解析
				changeRemark: false, // 修改备注
				drawer: false, // 解析列表
			},
			loading: {
				list: false,
				domainCheck: false, // ns检测
				nsCheck: false, // 域名检测
				recordFile: false, // 导出解析
				domainFile: false, // 导出域名
			},
			drawer: {
				records: { // 域名解析列表
					domain: undefined,
				}, // records
			},
		};
	},
	created() {
		console.log(` sub domain domain domainTableList create ... `);
		this.allProjects();
		this.projectTags();
		this.allDnsInstances();
		this.allHGroup();
		this.allHoster();
		this.allSuppliers();
	}, // created
	methods: {
		/**
		 * 得到所有项目
		 * 2022-03-02
		 */
		allProjects() {
			console.log(` allProjects ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_project_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				bakArr.unshift({id: '', name: '项目ALL'});
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.projs = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allProjects
		selectProject(val) {
			console.log(` select project [${this.sels.sproj}] ...`, val);
			this.projectTags();
		}, // selectProject
		/**
		 * 得到所有项目
		 * 2022-03-02
		 */
		projectTags() {
			console.log(` projectTags ... `);
			const params = {
				all: 1,
			};
			if (this.sels.sproj && this.sels.sproj !== '0') {
				params.project = this.sels.sproj;
			}
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_tag_list',
				own: this,
			};
			const that = this;
			that.loading.list = true;
			subReq(reqInfo, params).then((res)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				bakArr.unshift({id: '', name: '标签ALL'});
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.tags = bakArr;
				that.loading.list = false;
				that.sels.tags = [];
				that.getDatas();
			}).catch((res)=>{
				if (res) {
					console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				}
				that.loading.list = false;
			});
		}, // projectTags
		selectTag(val) {
			console.log(` select tag [${JSON.stringify(this.sels.stags)}] - [${JSON.stringify(val)}] ...`);
			this.getDatas();
		}, // selectTag
		/**
		 * 所有dns实例
		 */
		allDnsInstances() {
			console.log(` allDnsInstances ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_dns_instances',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.dnsInstances = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allDnsInstances
		/**
		 * 所有托管分组
		 */
		allHGroup() {
			console.log(` allHGroup ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_hgroup_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.hgroups = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // allHGroup
		/**
		 * 所有托管商账户
		 */
		allHoster() {
			console.log(` allHoster ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_hoster_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.hosters = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // allHoster
		/**
		 * 所有供应商账户
		 */
		allSuppliers() {
			console.log(` allSuppliers ... `);
			const params = {
				all: 1,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_supplier_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
				}
				console.log(` bData ${reqInfo.urlName} ... `, bakArr);
				that.list.suppliers = bakArr;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});

		}, // allSuppliers
		/**
		 * 通用文字搜索
		 */
		changeSels(fieldName) {
			console.log(` changeSels [${fieldName}] ... `);
			if (this.temp[fieldName] !== undefined) {
				this.sels[fieldName] = this.temp[fieldName].trim();
			}
			this.getDatas();
		}, // changeSels
		// 列表头部操作
		/**
		 * 批量搜索
		 * 2022-03-17
		 */
		changeBatchSearch() {
			let domain = this.temp.batchSearch;
			if (!domain) {
				this.sels.batchSearch = '';
				this.getDatas();
				return;
			}
			domain = domain.replace(/\n/g, ',');
			let tDomains = domain.split(',');
			let domains = [];
			tDomains.forEach((e)=>{
				e = e.trim();
				if (e.length > 3) {
					domains.push(e);
				}
			});
			if (!domains.length) {
				this.sels.batchSearch = '';
				this.temp.batchSearch = '';
				this.getDatas();
				return;
			}
			domains = Array.from(new Set(domains));
			this.sels.batchSearch = domains.join(',');
			this.temp.batchSearch = domains.join('\n');
			this.getDatas();
		}, // changeBatchSearch
		// 分配标签相关
		/**
		 * 变更分配用标签列表
		 * 2022-03-17
		 */
		changeDistTag(key) {
			console.log(` changeDistTag [${this.sels[key]}] ...`);
			let dt = this.sels[key].trim();
			let distTags = [];
			if (!dt) {
				distTags = [ ...this.list.tags];
				distTags.shift();
			} else {
				dt = dt.toLowerCase();
				this.list.tags.forEach((item)=>{
					if (!item.id) {
						return;
					}
					let nm = item.name.toLowerCase();
					if (nm.indexOf(dt) !== -1) {
						distTags.push(item);
					}
				});
			}
			this.list.distTags = distTags;
		}, // changeDistTag
		/**
		 * 分配标签请求
		 * 2022-03-17
		 */
		subDistTag(type, val) {
			console.log(` subDistTag [${val}] ... `);
			if (this.formData.selections.length === 0) {
				this.$message.warning(`请选择域名`);
				return;
			}
			const params = {
				domain_id_list: this.formData.selections,
				id: val + '',
			};
			let idName = '';
			this.list.distTags.forEach((tag) => {
				if (!idName && val === tag.id) {
					idName = tag.name;
					return true;
				}
			});
			const paramsDesc = {
				domain_id_list: this.formData.selectionNames,
				id: idName,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: type === 'add' ? 'put_tag' : 'patch_tag',
				own: this,
			};
			// console.log(` subDistTag [${JSON.stringify(params)}] ... `);
			// return;
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // subDistTag
		// 修改分组相关
		changeDistHGroup(val) {
			if (!val) {
				return;
			}
			console.log(` changeDistTag [${this.sels.distHGroup}] ...`, val);
			let distHGroups = [];
			if (!this.formData.selHGroupId) {
				// distHGroups = [ ...this.list.hgroups];
				// distHGroups.shift();
				this.$message.warning(`请先有效选择域名`);
				this.list.distHGroups = distHGroups;
				return
			} else {
				let dt = this.sels.distHGroup.trim();
				dt = dt.toLowerCase();
				this.list.hgroups.forEach((item)=>{
					if (!item.id) {
						return;
					}
					// console.log(` validate [${this.formData.selHGroupId}(${typeof(this.formData.selHGroupId)}) --> ${item.hoster_id}(${typeof(item.hoster_id)})] ... `);
					if (this.formData.selHGroupId !== (item.hoster_id + '')) {
						return;
					}
					if (dt) {
						let nm = item.group_name.toLowerCase();
						if (nm.indexOf(dt) !== -1) {
							distHGroups.push(item);
						}
					} else {
						distHGroups.push(item);
					}
				});
			} // btldr
			this.list.distHGroups = distHGroups;
		}, // changeDistHGroup
		subDistHGroup(val) {
			console.log(` subDistHGroup [${val}] ... `);
			const params = {
				domain_id_list: this.formData.selections,
				hgroup_id: val + '',
			};
			const paramsDesc = {
				domain_id_list: this.formData.selectionNames,
				hgroup_id: val + '',
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'patch_domain',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // subDistHGroup
		/**
		 * 显示域名下线弹窗
		 */
		openOffline() {
			if (this.formData.selections.length === 0) {
				this.$message.warning(`请先选择要下线域名`);
				return
			}
			this.show.offline = true;
		}, // openOffline
		/**
		 * 域名下线
		 */
		subOffline() {
			console.log(` subOffline ... `);
			const params = {
				token: '#{token}',
				domain_ids: this.formData.selections,
			};
			const paramsDesc = {
				domain_ids: this.formData.selectionNames,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'ws_domain_offline',
				own: this,
			};
			const that = this;
			subWS(reqInfo, params, paramsDesc, (res) => {
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.show.offline = false;
				// if (err) {
				// 	if (res && res.msg) {
				// 		that.$message.error(res.msg);
				// 	}
				// 	return;
				// }
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
			});
		}, // subOffline
		// 域名检测
		domainCheck(){
			console.log(` doaminCheck ... `);
			if (!this.formData.selectionNames.length) {
				this.$message.warning(`请先选择要检测域名`);
				return
			}
			const params = {
				domains: this.formData.selectionNames,
			};
			const paramsDesc = {
				domains: this.formData.selectionNames,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'post_domain_tcp_check',
				own: this,
			};
			const that = this;
			that.loading.domainCheck = true;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.loading.domainCheck = false;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.loading.domainCheck = false;
			});
		}, // domainCheck
		// NS检测
		nsCheck() {
			console.log(` nsCheck ... `);
			const params = {
				domain_id_list: this.formData.selections || [],
			};
			const paramsDesc = {
				domain_id_list: this.formData.selectionNames || [],
			};
			this.paramConditions(params, paramsDesc);
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'post_dig_domains_domain',
				own: this,
			};
			const that = this;
			that.loading.nsCheck = true;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
				that.loading.nsCheck = false;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.loading.nsCheck = false;
			});
		}, // nsCheck
		// 白名单相关
		whiteLock(val) {
			console.log(` whiteLock [${val}] ... `);
			if (this.formData.selections.length === 0) {
				this.$message.warning(`请先选择域名`);
				return
			}
			const params = {
				domain_id_list: this.formData.selections,
				white_lock: val,
			};
			const paramsDesc = {
				domain_id_list: this.formData.selectionNames,
				white_lock: val + '' === '1' ? '锁定' : '解锁',
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'put_domain',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
			});
		}, // whiteLock
		// 同步解析
		syncRecord() {
			console.log(` syncRecord ... `);
			if (this.formData.selections.length === 0) {
				this.$message.warning(`请先选择要解析域名`);
				return
			}
			const params = {
				domain_id_list: this.formData.selections,
			};
			const paramsDesc = {
				domain_id_list: this.formData.selectionNames,
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'post_sync_records',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
			});
		}, // syncRecord
		// 导出解析
		getRecordFile() {
			console.log(` getRecordFile ... `);
			const params = {};
			const paramsDesc = {};
			this.paramConditions(params, paramsDesc);
			if (this.formData.selections.length) {
				if (this.formData.selections.length === 1) {
					params.id = this.formData.selections[0];
					paramsDesc.id = this.formData.selectionNames[0];
				} else {
					params.id__in = this.formData.selections;
					paramsDesc.id__in = this.formData.selectionNames;
				}
			}
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_records_down',
				own: this,
				noJSON: true,
			};
			const that = this;
			that.loading.recordFile = true;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.downloadCode(res, "text/csv,charset=UTF-8", '解析记录表.csv');
				that.loading.recordFile = false;
				that.show.recordFile = false;
				if (that.$refs.popRecordFile && that.$refs.popRecordFile.doClose) {
					that.$refs.popRecordFile.doClose();
				}
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.loading.recordFile = false;
			});
		}, // getRecordFile
		// 导出域名
		getDomainFile() {
			console.log(` getDomainFile ... `);
			const params = {};
			const paramsDesc = {};
			this.paramConditions(params, paramsDesc);
			if (!Object.keys(params).length) {
				if (this.formData.selections.length === 0) {
					this.$message.warning(`至少选择一种条件，或至少勾选一条数据，才可进行导出...`);
					return
				}
			}
			params.resource = 'Domain';
			params.fields = 'name';
			if (this.formData.selections.length) {
				params['id__in'] = this.formData.selections.join(',') + ','; // 为了python的当前问题处理 2022-03-25
				paramsDesc['id__in'] = this.formData.selectionNames.join(',');
			}
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'file_get_export_domain',
				own: this,
				noJSON: true,
			};
			const that = this;
			that.loading.domainFile = true;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.downloadCode(res, "text/csv,charset=UTF-8", '域名记录表.csv');
				that.loading.domainFile = false;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.loading.domainFile = false;
			});
		}, // getDomainFile
		/**
		 * 下载内容
		 */
		downloadCode(data, type, name) {
			let filename = name;
			let blob = new Blob(["\ufeff" + data], {
				type: type,
			})
			let eleLink = document.createElement('a');
			eleLink.download = filename;
			eleLink.style.display = 'none';
			eleLink.href = window.URL.createObjectURL(blob);
			document.body.appendChild(eleLink);
			eleLink.click();
			document.body.removeChild(eleLink);
		}, // downloadCode

		/**
		 * 通用select变更触发
		 */
		changeSelect() {
			this.getDatas();
		}, // changeSelect
		/**
		 * 变更显示内容
		 */
		changeShow(name) {
			console.log(` changeShow [${name}] ... `);
			this.show[name] = !this.show[name];
		}, // changeShow
		/**
		 * 分页变更页数
		 * 2022-03-02
		 */
		changePaginationPage(page) {
			this.pagination.page = page;
			this.getDatas();
		}, // changePaginationPage
		/**
		 * 分页变更页数据量
		 * 2022-03-02
		 */
		changePaginationSize(size) {
			this.pagination.size = size;
			this.getDatas();
		}, // changePaginationSize

		/**
		 * 处理参数条件
		 * 2022-03-18
		 */
		paramConditions(params, paramsDesc) {
			if (this.sels.sproj && this.sels.sproj !== '0') {
				params['tags__project__id'] = this.sels.sproj;
				let pName = '';
				this.list.projs.forEach((d)=>{
					if (d.id + '' === this.sels.sproj) {
						pName = this.sels.sproj;
						return true;
					}
				});
				paramsDesc['tags__project__id'] = pName;
			}
			if (this.sels.stags && this.sels.stags.length) {
				params['tags__in'] = this.sels.stags.join(',') + ','; // 为了python的当前问题处理 2022-03-25
				let tNames = [];
				this.list.tags.forEach((d)=>{
					if (this.sels.stags.indexOf(d.id) !== -1) {
						tNames.push(d.name);
					}
				});
				paramsDesc['tags__in'] = tNames;
			}
			if (this.sels.domainCont) {
				params[this.sels.domainSearType] = this.sels.domainCont;
				paramsDesc[this.sels.domainSearType] = this.sels.domainCont;
			}
			if (this.sels.recordCont) {
				params[this.sels.recordSearType] = this.sels.recordCont;
				paramsDesc[this.sels.recordSearType] = this.sels.recordCont;
			}
			if (this.sels.remarkCont) {
				params['description__icontains'] = this.sels.remarkCont;
				paramsDesc['description__icontains'] = this.sels.remarkCont;
			}
			if (this.sels.nsCont) {
				params['s_name_servers__icontains'] = this.sels.nsCont;
				paramsDesc['s_name_servers__icontains'] = this.sels.nsCont;
			}
			if (this.sels.nsSearType) {
				if (this.sels.nsSearType === 's_name_servers') {
					params[this.sels.nsSearType] = '';
					paramsDesc['s_name_servers'] = '全部';
				} else {
					params[this.sels.nsSearType] = true;
					paramsDesc['s_name_servers'] = this.sels.nsSearType === 's_name_servers__isnull' ? '空' : '非空';
				}
			}
			// 筛选实例
			if (this.sels.dnsId) {
				params['dns_instance_id'] = this.sels.dnsId;
				let dName = '';
				this.list.dnsInstances.forEach((d)=>{
					if (d.id + '' === this.sels.dnsId) {
						dName = d.instance_id;
						return true;
					}
				});
				paramsDesc['dns_instance_id'] = dName;
			}
			// 托管分组
			if (this.sels.hgroupId) {
				if (this.sels.hgroupId === 'isnull') {
					params['h_group_id__isnull'] = true;
					paramsDesc['h_group__id'] = '空';
				} else {
					params['h_group__id'] = this.sels.hgroupId;
					let gName = '';
					this.list.hgroups.forEach((d)=>{
						if (this.sels.hgroupId === d.id + '') {
							gName = d.group_name;
							return true;
						}
					});
					paramsDesc['h_group__id'] = gName;
				}
			}
			// 托管商
			if (this.sels.hoster) {
				if (this.sels.hoster === 'isnull') {
					params['hoster_id__isnull'] = true;
					paramsDesc['hoster__vendor'] = '空';
				} else if (this.sels.hoster === 'notnull') {
					params['hoster_id__not_isnull'] = true;
					paramsDesc['hoster__vendor'] = '非空';
				} else {
					params['hoster__vendor'] = this.sels.hoster;
					paramsDesc['hoster__vendor'] = this.sels.hoster;
				}
			}
			// 供应商
			if (this.sels.supplier) {
				if (this.sels.supplier === 'isnull') {
					params['supplier_id__isnull'] = true;
					paramsDesc['supplier__vendor'] = '空';
				} else if (this.sels.supplier === 'notnull') {
					params['supplier_id__not_isnull'] = true;
					paramsDesc['supplier__vendor'] = '非空';
				} else {
					params['supplier__vendor'] = this.sels.supplier;
					paramsDesc['supplier__vendor'] = this.sels.supplier;
				}
			}
			// 托管商账号
			if (this.sels.hosterAcc) {
				params['hoster_id'] = this.sels.hosterAcc;
				let hName = '';
				this.list.hosters.forEach((d)=>{
					if (this.sels.hosterAcc === d.id + '') {
						hName = d.account;
						return true;
					}
				});
				paramsDesc['hoster_id'] = hName;
			}
			// 供应商账号
			if (this.sels.supplierAcc) {
				params['supplier_id'] = this.sels.supplierAcc;
				let sName = '';
				this.list.suppliers.forEach((d)=>{
					if (this.sels.supplierAcc === d.id + '') {
						sName = d.account;
						return true;
					}
				});
				paramsDesc['supplier_id'] = sName;
			}
			// 使用状态
			if (this.sels.useState) {
				params['use_state'] = this.sels.useState;
				switch (this.sels.useState) {
					case '1':
						paramsDesc['use_state'] = '未使用';
						break;
					case '2':
						paramsDesc['use_state'] = '使用中';
						break;
					case '3':
						paramsDesc['use_state'] = '已下线';
						break;
				}
			}
			// 白名单
			if (this.sels.whiteLock) {
				if (this.sels.whiteLock === 'isnull') {
					params['white_lock__isnull'] = true;
					paramsDesc['white_lock'] = '空';
				} else {
					params['white_lock'] = this.sels.whiteLock;
					if (this.sels.whiteLock === '1') {
						paramsDesc['white_lock'] = '已锁定';
					} else {
						paramsDesc['white_lock'] = '未锁定';
					}
				}
			}
			// 过期状态
			if (this.sels.expire) {
				switch (this.sels.expire) {
					case '0':
						params["s_expire_at__gt"] = this.$moment(new Date()).format('YYYY-MM-DD HH:mm:ss');
						paramsDesc['s_expire'] = '未过期';
						break;
					case '1':
						params["s_expire_at__lt"] = this.$moment(new Date()).format('YYYY-MM-DD HH:mm:ss');
						paramsDesc['s_expire'] = '已过期';
						break;
					case '2':
						params["s_expire_at__isnull"] = true;
						paramsDesc['s_expire'] = '无过期';
						break;
					default:
						break;
				}
			}
			// 批量搜索 2022-03-17
			if (this.sels.batchSearch) {
				this.sels.batchSearch = this.sels.batchSearch.trim();
				if (this.sels.batchSearch) {
					params["search"] = this.sels.batchSearch;
				}
			}
		}, // paramConditions
		/**
		 * TODO: 得到域名列表
		 * 2022-03-02
		 */
		getDatas() {
			console.log(` getDatas ... `);
			const params = {
				limit: this.pagination.size,
				page: this.pagination.page,
			};
			this.paramConditions(params, {});
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'get_domain_list',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params).then((res, apiInfo)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				let bakArr = [];
				if (res.data && Array.isArray(res.data)) {
					bakArr = res.data;
					if (res && res.count) {
						that.pagination.total = res.count;
					} else {
						that.pagination.total = 0;
					}
					bakArr.forEach((e)=>{
						if (e.hoster_id) {
							console.log(` has hoster_id [${e.id} -> ${e.hoster_id}] ... `, e);
						}
					});
					console.log(` bData ${reqInfo.urlName} ... `, bakArr);
					that.list.datas = bakArr;
					if (that.$refs.popBatchSearch && that.$refs.popBatchSearch.doClose) {
						that.$refs.popBatchSearch.doClose();
					}
				} else {
					that.$message.error(`接口${apiInfo.desc}:返回出现问题...`);
				}
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // getDatas
		/**
		 * 处理列表中的天数颜色内容
		 */
		tableDayColor(val) {
			// console.log(` tableDayColor 1 [${val}] ... `);
			const date = new Date(val);
			const date1 = new Date();
			return date > date1 ? '#52c41a' : 'red';
		}, // tableTimeColor
		/**
		 * 处理列表中的天内容
		 */
		tableDay(val) {
			// console.log(` tableDay 2 [${val}] ... `);
			const date = new Date(val);
			const date1 = new Date();
			let day = parseInt((date - date1) / (1000 * 60 * 60 * 24));
			return Math.abs(day);
		}, // tableDay
		// TODO: 列表中操作
		/**
		 * 勾选控制
		 */
		changeSelection(val) {
			// 变更选项
			console.log(` changeSelection ... `, val);
			let selIds = [];
			let selDomains = [];
			let selHGroupId = undefined;
			val.forEach((e)=>{
				if (selHGroupId !== '') {
					if (e.hoster_id) {
						if (selHGroupId === undefined) {
							selHGroupId = e.hoster_id;
						} else {
							if (selHGroupId !== e.hoster_id) {
								selHGroupId = '';
							}
						}
					} else {
						selHGroupId = '';
					}
				}
				selIds.push(e.id);
				selDomains.push(e.name);
			});
			this.formData.selections = selIds;
			this.formData.selectionNames = selDomains;
			this.formData.selHGroupId = selHGroupId ? selHGroupId + '' : '';
		}, // changeSelection
		/**
		 * 准备解析操作
		 * 2022-03-18
		 */
		readyResolution(data) {
			console.log(` readyResolution 11 `, data);
			this.drawer.records.domain = data;
			this.show.drawer = true;
		}, // readyResolution
		/**
		 * 准备备注
		 */
		readyToRemark(data) {
			console.log(` readyToRemark 12 `, data);
			this.formData.changeRemark.id = data.id;
			this.formData.changeRemark.name = data.name;
			this.formData.changeRemark.remark = data.description;
			this.show.changeRemark = true;
		}, // readyToRemark
		/**
		 * 提交备注
		 */
		subToRemark() {
			console.log(` subToRemark ... `);
			const params = {
				description: this.formData.changeRemark.remark.trim(),
			};
			const paramsDesc = {
				pathId: this.formData.changeRemark.name,
				description: this.formData.changeRemark.remark.trim(),
			};
			const reqInfo = {
				pageName: this.pageName,
				urlName: 'patch_domain_a',
				own: this,
			};
			const that = this;
			subReq(reqInfo, params, paramsDesc, that.formData.changeRemark.id).then((res, apiInfo)=>{
				// console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (res && res.msg) {
					that.$message.info(res.msg);
				}
				that.getDatas();
				that.show.changeRemark = false;
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
			});
		}, // subToRemark
		// 提交相关
		showBatchRemark() {
			console.log(` showBatchRemark ... `);
			this.show.batchRemark = true;
			this.formData.batchRemark.remark = '';
			this.changeBatchRemark(1);
		}, // showbatchRemark
		changeBatchRemark(val) {
			console.log(` changeBatchRemark [${val}] ... `);
			this.formData.batchRemark.type = val;
			this.formData.batchRemark.pholder = this.formData.batchRemark['pholder' + val];
		}, // changeBatchRemark
		/**
		 * 提交批量备注
		 */
		readyBatchRemark() {
			console.log(` readyBatchRemark ... [${JSON.stringify(this.formData.batchRemark)}] ...`);
			let remark = this.remarkData(this.formData.batchRemark.remark);
			let params = undefined;
			let paramsDesc = undefined;
			const reqInfo = {
				pageName: this.pageName,
				own: this,
			};
			if (this.formData.batchRemark.type == 1) {
				if (this.formData.selections.length === 0) {
					this.$message.warning(`请选择域名`);
					return
				}
				params = {
					domain_id_list: this.formData.selections,
					remarks: remark
				};
				paramsDesc = {
					domain_id_list: this.formData.selectionNames,
					remarks: remark
				};
				reqInfo.urlName = 'put_same_domain_remarks';
			} else {
				params = {
					domain_data: remark
				};
				paramsDesc = {
					domain_data: remark
				};
				reqInfo.urlName = 'put_domain_remarks';
			}
			const that = this;
			subReq(reqInfo, params, paramsDesc).then((res, apiInfo)=>{
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.show.batchRemark = false;
				that.getDatas();
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				that.show.batchRemark = false;
			});
		}, // readyBatchRemark
		remarkData(params) {
			console.log(` remarkData ... `);
			if (params == '') {
				return ''
			}
			let remarks = '';
			let arrData = '';
			if (this.formData.batchRemark.type == 1) {
				remarks = params.replace(/\n/g, ' ').replace(/(^\s+)|(\s+$)|\s+/g, ' ');
				arrData = remarks.split(',').map(e => e.trim()).filter(e => e != '').join('')
			} else {
				remarks = params.replace(/\n/g, ',').replace(/(^\s+)|(\s+$)|\s+/g, ' ');
				arrData = remarks.split(',').map(e => e.trim()).filter(e => e != '')
			}
			return arrData;
		}, // remarkData
		/**
		 * 向上的综合事件
		 */
		upCompreEvent(name, params) {
			this.$emit('compreEvent', name, params);
		}, // compreEvent
	}, // methods
}
</script>

<style lang="scss">
#sub_domain_ddtl{
	width: 100%;
	height: 100%;
	.font-cyan {
		color: #13C2C2;
	}
	.el-row {
		margin: 8px 8px;
		width: calc(100% - 16px);
		overflow: hidden;
		.el-radio-button {
			margin: 0 6px;
			overflow: hidden;
			background: aliceblue !important;
			border: 0 !important;
		}
		.el-radio-button__inner, .el-checkbox-button__inner {
			background: aliceblue !important;
			border: 0 !important;
		}
		.is-active {
			.el-radio-button__inner {
				color: #00adb5 !important;
				border-bottom: 1px solid #00adb5 !important;
			}
		}
		.is-checked {
			.el-checkbox-button__inner {
				color: #00adb5 !important;
				// border-bottom: 1px solid #00adb5 !important;
				box-shadow: 0 0 0 0 !important;
			}
		}
		.el-input {
			margin: 0 4px;
			max-width: calc(100% - 8px);
			.el-button {
				padding: 10px !important;
			}
		}
	}
	.sub_domain_list {
		margin-top: 24px;
		.el-row {
			margin: 8px 8px;
			width: calc(100% - 16px);
			display: flex;
			justify-content: flex-end;
			.el-button {
				margin-left: 6px;
			}
		}
		.el-table {
			margin-left: 8px;
			margin-right: 8px;
			width: calc(100% - 16px);
		}
		.el-table__row {
			.col_svg {
				display: inline-block;
				margin-right: 4px;
				width: 16px;
				height: 16px;
				overflow: hidden;
				background-size: 100% 100%;
				background-position: 50% 50%;
			}
		}
	}
}
.domain_dialog .el-dialog {
	width: 600px;
	display: flex;
	flex-direction: column;
	align-items: center;/*垂直居中*/
	justify-content: center;/*水平居中*/
	.el-dialog__header, .el-dialog__body, .el-dialog__footer{
		width: 100%;
	}
	.el-textarea {
		margin-top: 8px;
	}
	.el-dialog__title {
		margin-left: calc(50% - 36px);
	}
}
.domain_dropdown {
	max-height: 360px;
	overflow-y: auto;
}
</style>
