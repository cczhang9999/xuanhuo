<template>
	<!-- 导出操作/导出页面 -->
	<div class="sub_download_df">
		<el-descriptions title="导出操作" direction="vertical" :column="2" border>
			<el-descriptions-item label="不合理标签域名">
				<i class="el-icon-warning-outline"></i> 导出描述：<br />
				<div></div>同一个标签下域名条数少于2条（单个标签类别少于2个域名，域名灾备不合理或标签规划不合理）
			</el-descriptions-item>
			<el-descriptions-item>
				<template slot="label">
					<el-button type="primary" icon="el-icon-download" size="mini" @click="getHttpFile('get_tag_domain_filter_down', {}, '不合理标签域名.csv')"></el-button>
				</template>
			</el-descriptions-item>
		</el-descriptions>

		<el-descriptions title=" " direction="vertical" :column="2" border>
			<el-descriptions-item label="不合理预案域名">
				<i class="el-icon-warning-outline"></i> 导出描述：<br />
				<div></div>预案系统一个域名只配置了一个回源CDN的所有域名（域名CDN配置不合理）
			</el-descriptions-item>
			<el-descriptions-item>
				<template slot="label">
					<el-button type="primary" icon="el-icon-download" size="mini" @click="getHttpFile('get_single_vendor_domain_down', {}, '不合理预案域名.csv')"></el-button>
				</template>
			</el-descriptions-item>
		</el-descriptions>

		<el-descriptions title=" " direction="vertical" :column="2" border>
			<el-descriptions-item label="WAF回源域名单点">
				<i class="el-icon-warning-outline"></i> 导出描述：<br />
				<div></div>WAF回源不同地域的合集少于2条（WAF回源域名单点问题）
			</el-descriptions-item>
			<el-descriptions-item>
				<template slot="label">
					<el-button type="primary" icon="el-icon-download" size="mini" @click="getHttpFile('get_single_waf_domain_down', {single:'source_ips'}, 'WAF回源域名单点.csv')"></el-button>
				</template>
			</el-descriptions-item>
		</el-descriptions>

		<el-descriptions title=" " direction="vertical" :column="2" border>
			<el-descriptions-item label="WAF回源地域单点">
				<i class="el-icon-warning-outline"></i> 导出描述：<br />
				<div></div>WAF回源只配置单地域（防护节点只配置了一条）
			</el-descriptions-item>
			<el-descriptions-item>
				<template slot="label">
					<el-button type="primary" icon="el-icon-download" size="mini" @click="getHttpFile('get_single_waf_domain_down', {single:'routing_rules'}, 'WAF回源地域单点.csv')"></el-button>
				</template>
			</el-descriptions-item>
		</el-descriptions>

		<el-descriptions title=" " direction="vertical" :column="2" border>
			<el-descriptions-item label="CDN单回源域名">
				<i class="el-icon-warning-outline"></i> 导出描述：<br />
				<div></div>CDN域名只配置单条回源（端口不一样，回源一样，也属于单回源域名）
			</el-descriptions-item>
			<el-descriptions-item>
				<template slot="label">
					<el-button type="primary" icon="el-icon-download" size="mini" @click="getWsFile('ws_export_cdn_domain_single_source',{},'CDN单回源域名.csv')"></el-button>
				</template>
			</el-descriptions-item>
		</el-descriptions>
	</div>
</template>

<script>
import { domainReq, domainWs} from "./../subReqDomain"; // 通用请求模块

const pageName = '导出操作/导出页面';
const pagePath = 'download/downflie';

export default {
	name: 'DownloadDownflie',
	menuName: pageName, // 用于功能页菜单显示控制
	menuPath: pagePath, // 用于功能页菜单显示控制
	data() {
		return {
			pageName: pageName,
		};
	},
	methods: {
		/**
		 * 用过http方式得到文件内容
		 */
		getHttpFile(url, params, fileName) {
			console.log(` getHttpFile ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: url,
				own: this,
			};
			const that = this;
			domainReq(reqInfo, params).then((res)=>{
				console.log(` bak ${reqInfo.url} [${JSON.stringify(params)}] ... `, res);
				that.downloadCont(res, "text/csv,charset=UTF-8", fileName)
			}).catch((res)=>{
				console.log(` >> err bak ${reqInfo.url} [${JSON.stringify(params)}] ... `, res);
			});
		}, // getHttpFile
		/**
		 * 通过ws方式得到文件内容
		 */
		getWsFile(url, params, fileName) {
			console.log(` getWsFile ... `);
			const reqInfo = {
				pageName: this.pageName,
				urlName: url,
				own: this,
			};
			const that = this;
			domainWs(reqInfo, params, (res, err) => { // 未替换代理ws，因为后端还不能有效支持
				console.log(` bak ${reqInfo.urlName} [${JSON.stringify(params)}] ... `, res);
				if (err) {
					return;
				}

				let head = [{
						key: "0",
						title: "域名"
					},
					{
						key: "1",
						title: "厂家"
					},
					{
						key: "2",
						title: "账号"
					},
					{
						key: "3",
						title: "回源"
				}];
				let headStr = head ? head.map(item => {
					// this.format(item.title)
					return String(item.title).replace(/"/g, '""').replace(/(^[\s\S]*$)/, '"$1"');
				}).join(',') + '\n' : '';
				let keys = head ? head.map(item => item.key) : '';
				let dataStr = "";
				if (typeof(res) === 'string') {
					if (res.startsWith('[') && res.endsWith(']')) {
						res = JSON.parse(res);
					} else {
						that.$message.warning(`问题返回：${res}`);
						return;
					}
				}
				res.forEach((item, index) => {
					let dataString = '';
					for (let i = 0; i < keys.length; i++) {
						dataString += item[keys[i]] + ',';
					}
					dataStr += index < res.length ? dataString.replace(/,$/, '\n') : dataString.replace(/,$/, '');
				});
				that.downloadCont(headStr + dataStr, "text/csv,charset=UTF-8", fileName)
			});
		}, // getWsFile
		/**
		 * 下载文件
		 */
		downloadCont(data, type, name) {
			let filename = name;
			let blob = new Blob(["\ufeff" + data], {
				type: type,
			})
			let eleLink = document.createElement('a')
			eleLink.download = filename;
			eleLink.style.display = 'none';
			eleLink.href = window.URL.createObjectURL(blob);
			document.body.appendChild(eleLink);
			eleLink.click();
			document.body.removeChild(eleLink);
		}, // downloadCont
	},
}
</script>

<style lang="scss">
.sub_download_df {
	margin: 26px;
	.el-descriptions__table {
		border: 1px solid #e6ebf5 !important;
		th, td {
			border: 0px solid #fff !important;
		}
		th {
			border-bottom: 1px solid #e6ebf5 !important;
		}
		.el-descriptions-item__label {
			padding: 16px 24px;
			font-size: 14px;
			font-weight: 400;
			color: #000000 !important;
			.el-button {
				padding: 3px 6px !important;
				float: right;
				border-radius: 2px;
			}
		}
		.el-descriptions-item__content {
			padding: 14px 24px;
			font-size: 14px;
			color: rgba(00, 00, 00, 0.85) !important;
			line-height: 24px;
		}
		i {
			font-size: 20px;
			color: #FFBF00;
		}
		div {
			display: inline-block;
			margin-left: 28px;
			margin-right: 4px;
			width: 6px !important;
			height: 6px !important;
			overflow: hidden;
			border-radius: 50%;
			background-color: #1890FF;
		}
	}
}
</style>

