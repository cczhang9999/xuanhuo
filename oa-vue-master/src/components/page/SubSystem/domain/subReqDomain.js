// 针对域名系统的请求集合
import Vue from "vue";
import { getToken } from "@/assets/js/auth";
import { getSocket } from "@/utils/webSocketForProxy";

const reqConfig = {
	proCode: 'domain2',
	url: '/configuration/queryThirdApi',
	req: {
	},
};

/**
 * 请求参数说明
 * 只能返回String或Array
 * 2022-03-28
 */
const reqParamsDesc = {
	/**
	 * 替换模板
	 * @param {*} actionName 
	 * @param {*} paramsDesc 
	 * @param {*} temp 
	 */
	replaceTemp(actionName, paramsDesc, temp) {
		if (!paramsDesc) {
			return '';
		}
		let conts = [];
		if (temp) {
			let bakTemp = this._replace(paramsDesc, temp);
			if (bakTemp) {
				if (bakTemp.errKeys) {
					// 有问题数据
					conts.push(bakTemp.cont);
					conts.push(` err keys [${JSON.stringify(bakTemp.errKeys)}] .`);
				} else if (bakTemp.noReplace) {
					conts.push(bakTemp.cont);
				} else {
					// 唯一无问题情况
					return bakTemp.cont;
				}
			}
		}
		// 向下走通用模板
		let baseTemp = this[actionName];
		if (!baseTemp) {
			conts.push(`no config [${actionName}] temp .`);
			return conts;
		}
		this._baseTemp(conts, baseTemp(), paramsDesc);
		return conts;
	}, // reqParamsDesc.replaceTemp
	/**
	 * 基础的替换操作
	 * @param {*} paramsDesc 
	 * @param {String} temp 
	 * @param {String} actionName 
	 */
	_replace(paramsDesc, temp, actionName) {
		let sInd = temp.indexOf('${');
		let eInd = -1;
		let errKeys = [];
		let noRep = true;
		while (sInd !== -1) {
			eInd = temp.indexOf('}', sInd + 2);
			if (eInd === -1) {
				// 问题情况
				return undefined;
			}
			let key = temp.substring(sInd + 2, eInd);
			let val = this._keyData(paramsDesc, key);
			if (val === undefined) {
				// 问题数据
				sInd = temp.indexOf('${', eInd);
				errKeys.push(key);
				continue;
			}
			if (typeof(val) === 'object') {
				let tCont = '';
				if (Array.isArray(val)) {
					for (let ind in val) {
						if (tCont) {
							tCont += '，';
						}
						tCont += val[ind];
					}
				} else {
					for (let tk in val) {
						if (tCont) {
							tCont += '，';
						}
						tCont += tk + ': ' + val[tk];
					}
				}
				temp = temp.substring(0, sInd) + tCont + temp.substring(eInd + 1);
				// temp = temp.substring(0, sInd) + JSON.stringify(val) + temp.substring(eInd + 1);
			} else {
				temp = temp.substring(0, sInd) + val + temp.substring(eInd + 1);
			}
			if (noRep) {
				noRep = false;
			}
			sInd = temp.indexOf('${', sInd);
		}
		const bak = {
			cont: temp,
		};
		if (errKeys.length > 0) {
			bak.errKeys = errKeys;
		}
		if (noRep) {
			bak.noReplace = true;
		}
		return bak;
	}, // _replace
	/**
	 * 得到对象中，目标key的值
	 * @param {*} data 
	 * @param {String} key 
	 */
	_keyData(data, key) {
		let keys = key.split('.');
		keys = keys.filter((k)=>{
			return k.trim();
		});
		let d = data;
		keys.forEach((k)=>{
			if (d === undefined) {
				return true;
			}
			d = d[k];
		});
		return d;
	}, // _keyData
	/**
	 * 基础模板处理
	 * @param {Object} temp 
	 * @param {*} paramsDesc 
	 */
	_baseTemp(conts, temp, paramsDesc) {
		// conts.push('{');
		this.__inteDesc(conts, temp, paramsDesc, 1);
		// conts.push('}');
	}, // _baseTemp
	/**
	 * 整合说明内容
	 * @param {*} temp 
	 * @param {*} desc 
	 */
	__inteDesc(conts, temp, desc, lvl) {
		let tmp = { ...desc }; // 容错对象
		for (let key in temp) {
			let kv = tmp[key];
			delete tmp[key];
			if (kv === undefined) {
				// 跳过不存在的属性
				continue;
			}
			// bak[tmp[key]] = kv;
			let cont = `${temp[key + '.obj'] ? temp[key + '.obj'] : (temp[key] ? temp[key] : '')}(${key}): `;
			if (typeof(kv) === 'object') {
				// 因为是对象，需要考虑嵌套
				if (Array.isArray(kv)) {
					if (!kv.length) {
						cont += '无数据';
						conts.push(`<span style="margin-left:${8 * lvl}px;">${cont},</span>`);
					} else if (typeof(kv[0]) === 'object') {
						// 是数组对象
						// cont += '[{';
						conts.push(`<span style="margin-left:${8 * lvl}px;">${cont}</span>`);
						for (let i = 0; i < kv.length; i++) {
							this.__inteDesc(conts, temp[key], kv[i], lvl + 1);
							// if (i < kv.length - 1) {
							// 	conts.push(`<span style="margin-left:${8 * lvl}px;">；</span>`);
							// }
						}
						// conts.push(`<span style="margin-left:${8 * lvl}px;">； </span>`);
					} else {
						// cont += JSON.stringify(kv);
						cont += kv.join('，');
						conts.push(`<span style="margin-left:${8 * lvl}px;">${cont}， </span>`);
					}
				} else {
					// 单个对象
					// cont += '{';
					conts.push(`<span style="margin-left:${8 * lvl}px;">${cont}</span>`);
					this.__inteDesc(conts, temp[key], kv, lvl + 1);
					// conts.push(`<span style="margin-left:${8 * lvl}px;">},</span>`);
				}
			} else {
				cont += kv;
				conts.push(`<span style="margin-left:${8 * lvl}px;">${cont}，</span>`);
			}
		}
		if (Object.keys(tmp).length) {
			for (let key in tmp) {
				let cont = `omit_${key}:`;
				if (typeof(tmp[key]) === 'object') {
					let tCont = '';
					const tVal = tmp[key];
					if (Array.isArray(tVal)) {
						for (let ind in tVal) {
							if (tCont) {
								tCont += '，';
							}
							tCont += tVal[ind];
						}
					} else {
						for (let tk in tVal) {
							if (tCont) {
								tCont += '，';
							}
							tCont += tk + ': ' + tVal[tk];
						}
					}
					cont += tCont;
					// cont += JSON.stringify(tmp[key]);
				} else {
					cont += tmp[key] + '，';
				}
				conts.push(`<span style="margin-left:${8 * lvl}px;">${cont}</span>`);
			}
		}
	}, // __inteDesc
	'delete_project_a': () => { // tst ok 2022-04-01
		return { // TEMP --
			pathId: '删除项目',
		};
	}, // delete_project_a
	'put_project_a': () => { // tst ok 2022-04-01
		return {
			pathId: '原项目名',
			name: '新项目名',
			description: '描述',
			memo: '备注',
		};
	}, // put_project_a
	'post_project': () => { // tst ok 2022-04-01
		return {
			name: '项目名',
			description: '描述',
			memo: '备注',
		};
	}, // put_project_a

	'delete_tag_groups_a': () => { // tst ok 2022-04-01
		return { // TEMP --
			pathId: '删除标签组',
		};
	}, // delete_tag_groups_a
	'put_tag_groups_a': () => { // tst ok 2022-04-01
		return {
			pathId: '原标签组',
			name: '新标签组名',
			description: '描述',
			memo: '备注',
		};
	}, // put_tag_groups_a
	'post_tag_groups': () => { // tst ok 2022-04-01
		return {
			name: '标签组名',
			description: '描述',
			memo: '备注',
		};
	}, // post_tag_groups

	'put_batch_tag': () =>{ // tst ok 2022-04-01
		return { // TEMP --
			'p_tag_id': '变更标签组',
			'tag_id': '变更标签',
		};
	}, // put_batch_tag
	'delete_tag_a': () => { // tst ok 2022-04-01
		return { // TEMP --
			pathId: '删除标签',
		};
	}, // delete_tag_a
	'put_tag_a': () => { // tst ok 2022-04-01
		return {
			pathId: '原标签',
			name: '新标签名',
			'project_id': '关联项目',
			'group_id': '关联标签组',
			sort: '排序',
			memo: '新备注',
		};
	}, // put_tag_a
	'post_tag': () => { // tst ok 2022-04-01
		return {
			name: '标签名',
			'project_id': '关联项目',
			'group_id': '关联标签组',
			sort: '排序',
			public: '是否公开',
			memo: '备注',
		};
	}, // post_tag

	'post_project_auth': () => { // tst ok 2022-04-01
		return { // TEMP --
			'role_id': '角色',
			'project_id_list': '项目权限',
		};
	}, // post_project_auth
	'post_tag_auth': () => { // tst ok 2022-04-01
		return { // TEMP --
			'role_id': '角色',
			'tag_id_list': '标签权限',
			'select_all_project_list': '全选的项目',
		};
	}, // post_tag_auth

	'post_white_list': () => { // tst ok 2022-04-01
		return { // TEMP --
			'user_id_list': '新增白名单用户',
		};
	}, // post_white_list
	'delete_white_list': () => { // tst ok 2022-04-01
		return { // TEMP --
			'user_id_list': '删除白名单用户',
		};
	}, // delete_white_list

	'put_ssl_certs': () => { // tst ok 2022-04-01
		return {
			ids: '证书',
			remark: '备注',
		};
	}, // put_ssl_certs
	'delete_ssl_certs': () => { // tst ok 2022-04-01
		return { // TEMP --
			ids: '删除证书',
		};
	}, // delete_ssl_certs
	'delete_ssl_certs_a': () => { // tst ok 2022-04-01
		return { // TEMP --
			pathId: '删除证书',
		};
	}, // delete_ssl_certs_a
	'post_ssl_certs': () => { // tst ok 2022-04-01
		return {
			name: '证书名',
			cert: '证书内容',
			key: '密钥内容',
			remark: '描述',
		};
	}, // post_ssl_certs

	'put_tag': (paramsDesc) => { // tst ok 2022-04-01
		return { // TEMP --
			id: '分配标签',
			domain_id_list: '分配到域名',
		};
	}, // put_tag
	'patch_tag': (paramsDesc) => { // tst ok 2022-04-01
		return { // TEMP --
			id: '删除标签',
			domain_id_list: '从域名',
		};
	}, // patch_tag
	'patch_domain': () => { // tst ok 2022-04-01
		return { // TEMP --
			domain_id_list: '域名',
			hgroup_id: '修改到分组',
		};
	}, // patch_domain
	'post_domain_tcp_check': () => { // tst ok 2022-04-01
		return { // TEMP --
			domains: '检测域名',
		};
	}, // post_domain_tcp_check
	'post_dig_domains_domain': () => { // tst ok 2022-04-01
		return {
			domain_id_list: 'NS检测域名',
			tags__project__id: '项目',
			tags__in: '标签',
			name__icontains: '模糊域名',
			name: '精确域名',
			records__value__icontains: '模糊解析记录',
			records__value: '精确解析记录',
			description__icontains: '模糊备注',
			s_name_servers__icontains: '模糊NS',
			s_name_servers: '筛选NS',
			dns_instance_id: '实例',
			h_group__id: '托管分组',
			hoster__vendor: '托管商',
			supplier__vendor: '供应商',
			hoster_id: '托管商帐号',
			supplier_id: '供应商帐号',
			use_state: '使用状态',
			white_lock: '白名单',
			s_expire: '过期状态',
		};
	}, // post_dig_domains_domain
	'put_domain': () => { // tst ok 2022-04-01
		return { // TEMP --
			domain_id_list: '域名',
			white_lock: '白名单操作',
		};
	}, // put_domain
	'post_sync_records': () => { // tst ok 2022-04-01
		return { // TEMP --
			domain_id_list: '解析域名',
		};
	}, // post_sync_records
	'get_records_down': () => { // tst ok 2022-04-01
		return {
			id: '域名',
			id__in: '域名',
			tags__project__id: '项目',
			tags__in: '标签',
			name__icontains: '模糊域名',
			name: '精确域名',
			records__value__icontains: '模糊解析记录',
			records__value: '精确解析记录',
			description__icontains: '模糊备注',
			s_name_servers__icontains: '模糊NS',
			s_name_servers: '筛选NS',
			dns_instance_id: '实例',
			h_group__id: '托管分组',
			hoster__vendor: '托管商',
			supplier__vendor: '供应商',
			hoster_id: '托管商帐号',
			supplier_id: '供应商帐号',
			use_state: '使用状态',
			white_lock: '白名单',
			s_expire: '过期状态',
		};
	}, // get_records_down
	'file_get_export_domain': () => { // tst ok 2022-04-01
		return {
			id__in: '域名',
			tags__project__id: '项目',
			tags__in: '标签',
			name__icontains: '模糊域名',
			name: '精确域名',
			records__value__icontains: '模糊解析记录',
			records__value: '精确解析记录',
			description__icontains: '模糊备注',
			s_name_servers__icontains: '模糊NS',
			s_name_servers: '筛选NS',
			dns_instance_id: '实例',
			h_group__id: '托管分组',
			hoster__vendor: '托管商',
			supplier__vendor: '供应商',
			hoster_id: '托管商帐号',
			supplier_id: '供应商帐号',
			use_state: '使用状态',
			white_lock: '白名单',
			s_expire: '过期状态',
		};
	}, // file_get_export_domain
	'patch_domain_a': () => { // tst ok 2022-04-01
		return {
			pathId: '域名',
			description: '备注',
		};
	}, // patch_domain_a
	'put_same_domain_remarks': () => { // 批量域名相同备注 // tst ok 2022-04-01
		return { // TEMP --
			domain_id_list: '域名',
			remarks: '备注',
		};
	}, // put_same_domain_remarks
	'put_domain_remarks': () => { // 批量域名不同备注 // tst ok 2022-04-01
		return {
			domain_data: '域名与备注集合',
		};
	}, // put_domain_remarks

	'delete_record': () => { // tst ok 2022-04-01
		return { // TEMP --
			domain_id: '域名',
			record_id_list: '删除解析',
		};
	}, // delete_record
	'patch_record_pause': () => { // tst ok 2022-04-01
		return { // TEMP --
			domain_id: '域名',
			record_id_list: '暂停解析',
		};
	}, // patch_record_pause
	'patch_record_start': () => { // tst ok 2022-04-01
		return { // TEMP --
			domain_id: '域名',
			record_id_list: '开启解析',
		};
	}, // patch_record_start
	'put_record_a': () => { // tst ok 2022-04-01
		return {
			domain_id: '域名',
			pathId: '解析',
			record: '变更解析为',
			typ: '类型',
			value:  '类型值',
			ttl: 'TTL',
			mx: 'MX',
			ISPViewID: '线路',
		};
	}, // put_record_a
	'post_record': () => { // tst ok 2022-04-01
		return {
			domain_id: '域名',
			record: '新建解析',
			typ: '类型',
			value:  '类型值',
			ttl: 'TTL',
			mx: 'MX',
			ISPViewID: '线路',
		};
	}, // post_record
	'patch_record_a': () => { // tst ok 2022-04-01
		return {
			domain_id: '域名',
			pathId: '解析',
			description: '修改备注为',
		};
	}, // patch_record_a
	
	'delete_candidateIps_a':()=>{
		return {
			pathId: '目标IP',
		};
	}, //delete_candidateIps_a
	'delete_templates_a':()=>{
		return {
			pathId: '模板',
		};
	}, //delete_templates_a
	'batch_ip_del':()=>{
		return {
			ips: '选中IP',
		};
	}, //batch_ip_del
	'patch_template_cancel_bind_a':()=>{
		return {
			domain: '域名',
			pathId:  '当前模板'
		};
	}, // patch_template_cancel_bind_a	
	'get_restart_batch_purchase_task_a':()=>{
		return {
			task_id: '任务ID', // 没有名称,只显示id
		};
	}, // patch_template_cancel_bind_a
	'patch_templates_a': () => {
		return {
			backend_address: '后端地址',
			ip_list: '选择IP',
			name: '模板名称',
			project: '项目名称',
			url: 'Url地址',
			pathId:'被编辑模板名称'
		};
	}, // patch_templates_a
	'post_templates': () => {
		return {
			backend_address: '后端地址',
			ip_list: '选择IP',
			name: '模板名称',
			project: '项目名称',
			url: 'Url地址',
		};
	}, // post_templates
	'batch_buy_domain': () => {
		return { // TEMP --
			account_id: '账户名称',
			name_servers: 'NS列表',
			names: '购买域名',
		};
	}, // batch_buy_domain
	'get_account_detail_a': () => {
		return {
			pathId: '任务ID',
			detail: '任务详情',
		};
	}, // get_account_detail_a
	'post_batch_generated_domain': () => {
		return {
			length: '随机字符长度',
			num: '生成数量',
			prefix: '域名前缀',
			suffix: '域名后缀',
			tld: '域名类型',
		};
	}, // post_batch_generated_domain
	'post_batch_available_domain': () => {
		return {
			domains: "待检测域名",
			account_id: "账户名称",
		};
	}, // post_batch_available_domain

	'ws_bulk_domain': () => { // tst ok 2022-04-01
		return {
			hoster_id: '托管商账号',
			dns_instance_id: '实例',
			domains: '添加域名',
			tag_id: '标签',
			group_id: '分组',
		};
	}, // ws_bulk_domain
	'ws_bulk_record': () => { // tst ok 2022-04-01
		return {
			domains: '添加域名',
			'records.obj': '解析',
			records: {
				record: '主机记录',
				typ: '类型',
				value: '记录值',
				ISPViewID: '线路',
				mx: 'MX',
				ttl: 'TTL',
				description: '备注',
			},
		};
	}, // ws_bulk_record
	'ws_bulk_record2': () => { // tst ok 2022-04-01
		return {
			vendor: '格式',
			lines: '域名记录',
		};
	}, // ws_bulk_record2
	'ws_bulk_modify_record': () => { // tst ok 2022-04-01
		return { // TEMP --
			match_mode: '格式',
			lines: '域名记录',
			record: '主机记录',
			value: '记录值',
			ttl: 'TTL',
		};
	}, // ws_bulk_modify_record
	'ws_bulk_record_udapte': () => { // tst ok 2022-04-01
		return { // TEMP --
			vendor_id: 'CDN厂商',
			domains: '域名记录',
			value: '记录值',
		};
	}, // ws_bulk_record_udapte
	'ws_bulk_del_record': () => { // tst ok 2022-04-01
		return { // TEMP --
			lines: '域名记录',
		};
	}, // ws_bulk_del_record
	'ws_bulk_nameservers': () => { // tst ok 2022-04-01
		return { // TEMP --
			domains: '添加域名',
			nameservers: 'NS',
		};
	}, // ws_bulk_nameservers
	'ws_bulk_domain_delete': () => { // tst ok 2022-04-01
		return { // TEMP --
			hoster_id: '帐号',
			domains: '移除域名',
		};
	}, // ws_bulk_domain_delete
	'ws_gfw_record_udapte': () => { // tst ok 2022-04-01
		return {
			cname: 'CNAME',
		};
	}, // ws_gfw_record_udapte
	'ws_bulk_bind_instance': () => { // tst ok 2022-04-01
		return {
			hoster_id: '托管商账号',
			dns_instance_id: '实例',
			domains: '添加域名',
		};
	}, // ws_bulk_bind_instance
	'ws_domain_offline': () => { // tst ok 2022-04-01
		return { // TEMP --
			domain_ids: '域名',
		};
	}, // ws_domain_offline

	'ws_template_attach_domains': () => {
		return {
			temName: '模板名称',
			domains: '域名',
		};
	}, // ws_template_attach_domains

	// 托管商 begin
	'file_get_export_hoster':()=>{
		return {
			hoster_id__in: '导出账号列表',
		};
	},
	'patch_hoster':()=>{
		return { // TEMP --
			id_list: '重置状态账号列表',
		};
	},
	'post_dig_domains_hoster':()=>{
		return { // TEMP --
			hoster_id_list: 'NS检测账号列表',
		};
	},
	'post_sync_hoster_domain':()=>{
		return { // TEMP --
			hoster_id_list: '同步域名账号列表',
		};
	},
	'post_sync_hoster_record':()=>{
		return { // TEMP --
			hoster_id_list: '同步解析账号列表',
		};
	},
	'post_sync_hoster_hgroup':()=>{
		return { // TEMP --
			hoster_id_list: '同步分组账号列表',
		};
	},
	'post_sync_hoster_dns_instance':()=>{
		return { // TEMP --
			hoster_id_list: '同步账号实例账号列表',
		};
	},
	'post_some_hoster':()=>{
		return { // TEMP --
			hoster_id_list: '同步指定域名账号列表',
			domains: '同步指定域名域名列表',
		};
	},
	'post_hoster':()=>{
		return {
			user_id: '云盾ID',
			name_servers:  'NS特征值',
			account:  '账户名称',
			key:  'key',
			memo:  '备注',
			password:  '密码',
			secret:  'secret',
			url:  'URL',
			vendor:  '托管商',
		};
	},
	'put_hoster_a':()=>{
		return {
			user_id: '云盾ID',
			name_servers:  'NS特征值',
			account:  '账户名称',
			key:  'key',
			memo:  '备注',
			password:  '密码',
			secret:  'secret',
			url:  'URL',
			vendor:  '托管商',
		};
	},
	'delete_hoster_a':()=>{
		return { // TEMP --
			id: '账号',
		};
	},
	// 托管商 end
	//供应商bagin
	'file_get_export_supplier':()=>{
		return {
			supplier_id__in: '导出账号列表',
		};
	},
	'patch_supplier':()=>{
		return { // TEMP --
			id_list: '重置状态账号列表',
		};
	},
	'post_dig_domains_supplier':()=>{
		return { // TEMP --
			supplier_id_list: 'NS检测账号列表',
		};
	},
	'post_domain':()=>{
		return { // TEMP --
			supplier_id_list: '同步域名账号列表',
		};
	},
	'post_some_domain':()=>{
		return { // TEMP --
			supplier_id_list: '同步指定域名账号列表',
			domains: '同步指定域名域名列表',
		};
	},
	'post_supplier':()=>{
		return {
			account:  '账户名称',
			key:  'key',
			memo:  '备注',
			password:  '密码',
			secret:  'secret',
			url:  'URL',
			vendor:  '供应商',
		};
	},
	'put_supplier_a':()=>{
		return {
			account:  '账户名称',
			key:  'key',
			memo:  '备注',
			password:  '密码',
			secret:  'secret',
			url:  'URL',
			vendor:  '供应商',
		};
	},
	'delete_supplier_a':()=>{
		return { // TEMP --
			id: '账号',
		};
	},
	//供应商bend
	//托管商分组begin
	'post_hgroup':()=>{
		return {
			group_name:  '分组名称',
			hoster_id:  '关联账号',
			memo:  '备注',
			display_order:  '标签排序'
		};
	},
	'put_hgroup_a':()=>{
		return {
			group_name:  '分组名称',
			hoster_id:  '关联账号',
			memo:  '备注',
			display_order:  '标签排序'
		};
	},
	'delete_hgroup_a':()=>{
		return { // TEMP --
			id: '分组名',
		};
	},
	//托管商分组end
	//线路begin
	'put_ispview':()=>{
		return {
			ispview_id: '子线路',
			parent_id: '父线路'
		};
	},
	//线路end
};

function putReqInfo(name, url, method, desc) {
	reqConfig.req[name] = {
		name: name,
		url: url,
		method: method,
		desc: desc,
		needReplace: name.endsWith('_a') ? true : false,
	};
}
// 域名
putReqInfo('get_domain_list','/v2/domains/','GET','分页域名列表');
putReqInfo('put_domain_remarks','/v2/domain_remarks/','PUT','批量域名不同备注');
putReqInfo('put_same_domain_remarks','/v2/same_domain_remarks/','PUT','批量域名相同备注');
// putReqInfo('put_domain_offline','/v2/domain_offline/','PUT','下线域名（废）'); // del 无用
putReqInfo('patch_domain','/v2/domains/','PATCH','修改分组');
putReqInfo('patch_domain_a','/v2/domains/{rep}','PATCH','编辑域名备注');
putReqInfo('put_domain','/v2/domains/','PUT','锁定、解锁白名单');
// putReqInfo('delete_domain_a','/v2/domains/{rep}','DELETE','删除域名（废）'); // del 无用
// 解析
putReqInfo('get_record_list','/v2/records/','GET','分页主机解析列表');
// putReqInfo('patch_record','/v2/records/','PATCH','域名解析批量开启'); // del 根据具体功能拆分下2
putReqInfo('patch_record_start','/v2/records/','PATCH','域名解析批量开启'); // add 2022-03-25
putReqInfo('patch_record_pause','/v2/records/','PATCH','域名解析批量暂停'); // add 2022-03-25
putReqInfo('patch_record_a','/v2/records/{rep}','PATCH','变更主机指定解析备注');
putReqInfo('post_record','/v2/records/','POST','新建主机解析');
putReqInfo('put_record_a','/v2/records/{rep}','PUT','编辑主机解析');
putReqInfo('delete_record','/v2/records/','DELETE','批量删除主机解析');
// putReqInfo('delete_record_a','/v2/records/{rep}','DELETE','删除主机解析'); // del 无用
putReqInfo('post_sync_records','/v2/sync_records/','POST','批量同步解析域名');
putReqInfo('get_records_down','/v2/records/down/','GET','导出域名解析');
putReqInfo('post_domain_tcp_check','/v2/domain_tcp_check/','POST','批量域名检测');
// putReqInfo('post_dig_domains','/v2/dig_domains','POST','NS检测'); // 根据具体功能拆分下3
putReqInfo('post_dig_domains_domain','/v2/dig_domains','POST','NS检测-域名'); // add  2022-03-25
putReqInfo('post_dig_domains_hoster','/v2/dig_domains','POST','NS检测-托管商'); // add 2022-03-25
putReqInfo('post_dig_domains_supplier','/v2/dig_domains','POST','NS检测-供应商'); // add 2022-03-25
putReqInfo('get_dns_instances','/v2/dns_instances/','GET','DNS实例列表');
// putReqInfo('file_get_export','/v2/export/','GET','导出域名'); // 根据具体功能拆分下3
putReqInfo('file_get_export_domain','/v2/export/','GET','导出域名-域名'); // add 2022-03-25
putReqInfo('file_get_export_hoster','/v2/export/','GET','导出域名-托管商'); // add 2022-03-25
putReqInfo('file_get_export_supplier','/v2/export/','GET','导出域名-供应商'); // add 2022-03-25
// 项目
putReqInfo('get_project_list','/v2/projects/','GET','分页项目列表');
putReqInfo('post_project','/v2/projects/','POST','新建项目');
putReqInfo('put_project_a','/v2/projects/{rep}','PUT','编辑项目');
putReqInfo('delete_project_a','/v2/projects/{rep}','DELETE','删除项目');
// 标签
putReqInfo('get_tag_list','/v2/tags/','GET','分页标签列表');
putReqInfo('post_tag','/v2/tags/','POST','新增标签');
putReqInfo('put_tag_a','/v2/tags/{rep}','PUT','编辑标签');
putReqInfo('delete_tag_a','/v2/tags/{rep}','DELETE','删除标签');
// 托管分组
putReqInfo('get_hgroup_list','/v2/hgroups/','GET','分页托管分组列表');
putReqInfo('post_hgroup','/v2/hgroups/','POST','新增托管分组');
putReqInfo('put_hgroup_a','/v2/hgroups/{rep}','PUT','编辑托管分组');
putReqInfo('delete_hgroup_a','/v2/hgroups/{rep}','DELETE','删除托管分组');
// 供应商账户 2000-03-09
putReqInfo('get_supplier_list','/v2/suppliers/','GET','分页供应商账户');
putReqInfo('patch_supplier','/v2/suppliers/','PATCH','批量重置供应商状态');
putReqInfo('post_supplier','/v2/suppliers/','POST','新增供应商账户');
putReqInfo('put_supplier_a','/v2/suppliers/{rep}','PUT','编辑供应商账户');
putReqInfo('delete_supplier_a','/v2/suppliers/{rep}','DELETE','删除供应商账户');
// putReqInfo('post_supplier_a','/v2/sync_supplier/{rep}','POST','批量同步供应商域名'); // del 无用
putReqInfo('post_some_domain','/v2/sync_supplier/some_domain/','POST','同步指定域名');
putReqInfo('post_domain','/v2/sync_supplier/domain/','POST','同步域名');

// 托管商账户 2000-03-09
putReqInfo('get_hoster_list','/v2/hosters/','GET','分页托管商账号列表');
putReqInfo('patch_hoster','/v2/hosters/','PATCH','重置托管商账号状态');
putReqInfo('post_hoster','/v2/hosters/','POST','新增托管商账号');
putReqInfo('put_hoster_a','/v2/hosters/{rep}','PUT','编辑托管商账号');
putReqInfo('delete_hoster_a','/v2/hosters/{rep}','DELETE','删除托管商账号');
// putReqInfo('post_hoster_a','/v2/sync_hoster/{rep}','POST','同步托管商账号实例'); // del 无用
putReqInfo('post_sync_hoster_domain','/v2/sync_hoster/domain/','POST','同步域名');
putReqInfo('post_sync_hoster_record','/v2/sync_hoster/record/','POST','同步解析');
putReqInfo('post_sync_hoster_hgroup','/v2/sync_hoster/hgroup/','POST','同步分组');
putReqInfo('post_sync_hoster_dns_instance','/v2/sync_hoster/dns_instance/','POST','同步账号实例');
putReqInfo('post_some_hoster','/v2/sync_hoster/some_domain/','POST','同步指定托管商域名');
// 线路 2000-03-11
putReqInfo('get_ispview','/v2/ispview/','GET','分页线路列表');
putReqInfo('post_ispview','/v2/ispview/','POST','同步线路');
putReqInfo('put_ispview','/v2/ispview/','PUT','设置层级'); // 同页面存在拖拽与直接操作，这里暂定认为一个操作

putReqInfo('get_cdn_vendor_list','/v2/cdn_vendors/','GET','分页CDN厂商列表');
// 证书 2000-03-14
putReqInfo('get_ssl_certs_list','/v2/ssl_certs/','GET','分页证书列表');
putReqInfo('post_ssl_certs','/v2/ssl_certs/','POST','新增证书');
putReqInfo('put_ssl_certs','/v2/ssl_certs/','PUT','批量修改备注');
// putReqInfo('put_ssl_certs_a','/v2/ssl_certs/{rep}','PUT','编辑证书'); // del 无用
putReqInfo('delete_ssl_certs','/v2/ssl_certs/','DELETE','批量删除证书');
putReqInfo('delete_ssl_certs_a','/v2/ssl_certs/{rep}','DELETE','删除证书');
// 标签组 2022-03-15
putReqInfo('get_tag_groups','/v2/tag_groups/','GET','分页标签组列表');
putReqInfo('post_tag_groups','/v2/tag_groups/','POST','新增标签组');
putReqInfo('put_tag_groups_a','/v2/tag_groups/{rep}','PUT','编辑标签组');
putReqInfo('delete_tag_groups_a','/v2/tag_groups/{rep}','DELETE','删除标签组');
// 购买域名、标签 2022-03-16
// putReqInfo('post_domains_purchase','/v2/domains/purchase','POST','购买域名'); // del 无用
putReqInfo('put_tag','/v2/tags/','PUT','批量分配标签'); // upd 说明2022-03-25
putReqInfo('patch_tag','/v2/tags/','PATCH','批量移除标签'); // upd 说明2022-03-25
putReqInfo('put_batch_tag','/v2/batch_tag/','PUT','变更标签组');
// putReqInfo('get_domains_templates','/v2/domains/templates','GET','分页域名购买模板列表'); // del 无用
// 配置管理/权限管理 2022-03-16
putReqInfo('get_tag_auth','/v2/tag_auth/','GET','标签权限列表');
putReqInfo('post_tag_auth','/v2/tag_auth/','POST','设置标签权限');
putReqInfo('get_project_auth','/v2/project_auth/','GET','项目权限列表');
putReqInfo('post_project_auth','/v2/project_auth/','POST','设置项目权限');
putReqInfo('get_role_list','/v2/roles/','GET','分页角色列表');
// 配置管理/白名单管理 2022-03-16
putReqInfo('get_white_list','/v2/white_list/','GET','分页白名单列表');
putReqInfo('post_white_list','/v2/white_list/','POST','新增白名单');
putReqInfo('delete_white_list','/v2/white_list/','DELETE','删除白名单');
// putReqInfo('get_user_list','/v2/users/','GET','分页用户列表');
putReqInfo('get_user_list','/v2/simple_users/','GET','分页用户列表');

// 导出文件 2022-03-12
putReqInfo('get_tag_domain_filter_down','/v2/tag_domain_filter_down','GET','导出不合理标签域名'); // download 直接请求域名系统
putReqInfo('get_single_vendor_domain_down','/v2/single_vendor_domain_down','GET','导出不合理预案域名'); // download 直接请求域名系统
putReqInfo('get_single_waf_domain_down','/v2/single_waf_domain_down/','GET','导出WAF回源域名单点'); // download 直接请求域名系统
// putReqInfo('get_cdn_domain_single_source_down','/v2/cdn_domain_single_source_down/','GET','导出CDN单回源域名'); // del 无用

// 13个ws接口
// 域名解析/批量操作 2000-03-10
putReqInfo('ws_bulk_domain','/v2/bulk_domain/','WS','添加域名');
putReqInfo('ws_bulk_record','/v2/bulk_record/','WS','添加解析(多对多)');
putReqInfo('ws_bulk_record2','/v2/bulk_record2/','WS','添加解析(自定义)');
putReqInfo('ws_bulk_modify_record','/v2/bulk_modify_record/','WS','批量修改解析');
putReqInfo('ws_bulk_record_udapte','/v2/bulk_record_udapte/','WS','批量修改解析(CDN)');
putReqInfo('ws_bulk_del_record','/v2/bulk_del_record/','WS','批量删除解析');
putReqInfo('ws_bulk_nameservers','/v2/bulk_nameservers/','WS','批量修改NS');
putReqInfo('ws_bulk_domain_delete','/v2/bulk_domain_delete/','WS','批量移除托管商');
putReqInfo('ws_gfw_record_udapte','/v2/gfw_record_udapte/','WS','域名检测');
putReqInfo('ws_bulk_bind_instance','/v2/bulk_bind_instance/','WS','绑定域名实例');
//  2000-03-10
putReqInfo('ws_domain_offline','/v2/domain_offline/','WS','域名下线');
putReqInfo('ws_export_cdn_domain_single_source','/v2/export_cdn_domain_single_source/','WS','CDN单回源域名');
putReqInfo('ws_template_attach_domains','/v2/template_attach_domains','WS','批量关联模板');

// 购买域名接口
// putReqInfo('get_buy_domain_list','/v2/domains/','GET','域名列表列表页接口'); // del 无用
putReqInfo('get_buy_tem_list','/v2/domains/templates/','GET','获取模板列表页面接口');
putReqInfo('get_buy_task_list','/v2/get_batch_purchase_task_list2/','GET','批量购买任务管理列表页接口');
putReqInfo('get_buy_buy_task_list','/v2/get_batch_purchase_task_list/','GET','自动购买任务管理列表页接口');
putReqInfo('get_batch_purchase_task_log_a','/v2/get_batch_purchase_task_log/{rep}','GET','详情日志');
putReqInfo('get_restart_batch_purchase_task_a','/v2/restart_batch_purchase_task/{rep}','GET','任务重启');
putReqInfo('get_candidateIps','/v2/domains/candidateIps/','GET','IP列表页');
putReqInfo('delete_candidateIps_a','/v2/domains/candidateIps/{rep}','DELETE','IP删除单项');
putReqInfo('batch_ip', '/v2/candidate_ip_batch_process/', 'POST', 'IP批量搜索操作'); // upd  说明
putReqInfo('batch_ip_add', '/v2/candidate_ip_batch_process/', 'POST', 'IP批量增加操作'); // add 2022-03-25
putReqInfo('batch_ip_del', '/v2/candidate_ip_batch_process/', 'POST', 'IP批量删除操作'); // add 2022-03-25
putReqInfo('post_templates', '/v2/domains/templates/', 'POST', '模板新增');
putReqInfo('patch_templates_a', '/v2/domains/templates/{rep}', 'PATCH', '模板修改');
putReqInfo('get_filter_templates', '/v2/filter_templates?category=ip', 'POST', '模板管理中的IP搜索');
putReqInfo('get_templates_bind_domain_a', '/v2/domains/templates/{rep}/domains', 'GET', '模板管理中获取已绑定域名');
putReqInfo('delete_templates_a', '/v2/domains/templates/{rep}', 'DELETE', '删除模板');
putReqInfo('batch_buy_domain', '/v2/batch_purchase', 'POST', '批量购买域名');
putReqInfo('get_account_list', '/v2/suppliers/', 'GET', '购买账户列表');
putReqInfo('get_account_detail_a', '/v2/batch_purchase_result/{rep}/', 'GET', '购买账户查询任务详情');
putReqInfo('patch_template_cancel_bind_a', '/v2/domains/templates/{rep}/domains/', 'PATCH', '模板管理的取消绑定域名');
putReqInfo('post_batch_generated_domain', '/v2/domains/random/', 'POST', '批量生成域名');
putReqInfo('post_batch_available_domain', '/v2/domains/available/', 'POST', '批量查询域名是否可用');

// 日志管理
putReqInfo('get_rlogs','/v2/rlogs/','GET','日志解析');

// 开发测试用
const tst_sub_req = false;
// 开发测试用
function tstBaseTemp(tarInfo, dataDesc, params, req) {
	let reqDesc = req.desc;
	let temp = '';
	let operDesc = reqParamsDesc.replaceTemp(tarInfo.urlName, dataDesc, temp);
	let hasErr = true;
	if (typeof(operDesc) === 'string') {
		operDesc = [operDesc];
		hasErr = false;
	}
	params.operDesc = operDesc;
	const upParams = {
		pageName: tarInfo.pageName,
		apiName: reqDesc,
		reqInfo: req,
		params: params,
		hasErr: hasErr,
		bakData: {id: new Date().getTime() + ''},
	};
	tarInfo.own.$emit('compreEvent', 'approval', upParams);
}

/**
 * 进行请求
 * @param {*} tarInfo
 * @param {*} data
 */
export function subReq(tarInfo, data, dataDesc, id) {
	// 特殊处理导出返回值不需要转换isConvert
	const noJSON = tarInfo.noJSON
	let req = reqConfig.req[tarInfo.urlName];
	let that = tarInfo.own ? tarInfo.own : Vue.prototype;
	if (!req || !req.url) {
		that.$message.error(`目标请求:${tarInfo.tarInfo}，还未注册，请到“components/page/SubSystem/domain/subReqDomain.js”文件进行注册...`);
		return;
	}
	if (dataDesc && typeof(dataDesc) !== 'object') {
		// 处理请求说明初期，容错用，处理好dataDesc后移除该部分 2022-03-28
		id = dataDesc;
		dataDesc = undefined;
	}
	// let operDesc = undefined;
	// if (dataDesc && typeof(dataDesc) === 'object') {
	// 	if (reqParamsDesc) {
	// 		const reqParam = reqParamsDesc[tarInfo.urlName];
	// 		if (reqParam) {
	// 			operDesc = reqParam(dataDesc);
	// 		}
	// 	}
	// }
	let url = req.url;
	if (req.needReplace) {
		if (id === undefined) {
			id = '';
		}
		url = url.replace(/{rep}/g, id);
	}
	let params = {
		menu: tarInfo.pageName,
		actionCode: tarInfo.urlName,
		apiname: req.desc,
		projectCode: reqConfig.proCode,
		url: url,
		method: req.method,
		paramMap: data,
		// operDesc: '', // add 2022-03-28
	};
	// if (operDesc) {
	// 	if (operDesc.length) {
	// 		if (typeof(operDesc) === 'object') {
	// 			params.operDesc = JSON.stringify(operDesc);
	// 		} else {
	// 			params.operDesc = operDesc;
	// 		}
	// 	}
	// }
	if (tst_sub_req && reqParamsDesc[tarInfo.urlName]) { // 开发测试用
		tstBaseTemp(tarInfo, dataDesc, params, req);
		return new Promise((resolve, reject) => {});
	}
	return new Promise((resolve, reject) => {
		const url = that.baseURL + reqConfig.url;
		that.$postNoQS(url, params).then((res) => {
			if (!res) {
				that.$message.error(`请求:${url}，出现问题，请联系管理员...`);
				return;
			}
			if (res.code === 0 && res.object) {
				let obj = res.object;
				// 特殊处理导出返回值不需要转换JSON
				if(!noJSON){
					if (typeof(obj) === 'string') {
						obj = JSON.parse(obj);
					}
					if (!obj) {
					} else if (!obj.data) {
						if (obj.msg) {
							that.$message.info(obj.msg);
						} else {
						}
					}
				}
				resolve(obj, req);
			} else if (res.code === 4002) {
				// TODO: 需要记录到审核的请求
				console.log(` need approval ... `, req, params);
				let reqDesc = req.desc;
				let temp = '';
				if (res.object && res.object.operateAction) {
					reqDesc = res.object.operateAction;
					temp = res.object.operationDesc;
				}
				that.$message.warning(`需要被审核的操作:${reqDesc}`);
				if (tarInfo.own) {
					let operDesc = reqParamsDesc.replaceTemp(tarInfo.urlName, dataDesc, temp);
					let hasErr = true;
					if (typeof(operDesc) === 'string') {
						operDesc = [operDesc];
						hasErr = false;
					}
					params.operDesc = operDesc;
					const upParams = {
						pageName: tarInfo.pageName,
						apiName: reqDesc,
						reqInfo: req,
						params: params,
						hasErr: hasErr,
					};
					if (res.object) {
						let obj = res.object;
						if (typeof(obj) === 'string') {
							if (obj.startsWith('{') && obj.endsWith('}')) {
								obj = JSON.parse(obj);
							}
						}
						upParams.bakData = obj;
					}
					tarInfo.own.$emit('compreEvent', 'approval', upParams);
				}
				reject();
			} else if (res.code === 4099) {
				// TODO 上线正式前删除该逻辑
				that.$message.error(`websock代理正在迁移到subWS函数中,暂不用测试`);
				// // 需要ws，先简单处理
				// domainWs(tarInfo, data, (res, err) => {
				// 	// 当前只能有效回调一次，多次调用问题，之后再说 2022-03-21
				// 	if (err) {
				// 		reject(res ? res : err);
				// 	} else {
				// 		resolve(res, err);
				// 	}
				// });
			} else if (res.msg) {
				that.$message.error(`错误的消息${(res.code !== undefined) ? res.code : ''}:${res.msg}`);
				reject();
			} else {
				that.$message.error(`请求:${url}，出现问题，请联系管理员...`);
				reject();
			}
		}).catch((err) => {
			reject(err);
		});
	});
}
const getWsUrl=()=>{
	let baseUrl = ''
	switch (process.env.NODE_ENV) {
		case "development":
			baseUrl = (window.location.protocol === 'https:' ? 'wss' : 'ws') + '://172.26.144.17:8099/ws';
			break;
		case "ceshi":
			// baseUrl = (window.location.protocol === 'https:' ? 'wss' : 'ws') + '://flow-dev.itcom888.com/apiws';
			baseUrl = (window.location.protocol === 'https:' ? 'wss' : 'ws') + '://dev.itcom888.com/api/flow/ws'; // 2022-06-23
			break;
		case "production":
			// baseUrl = (window.location.protocol === 'https:' ? 'wss' : 'ws') + '://flow.itcom888.com/apiws';
			baseUrl = (window.location.protocol === 'https:' ? 'wss' : 'ws') + '://c.zfit999.com/api/flow/ws'; // 2022-06-23
			break;
		default:
			return;
	}
	return baseUrl;
}
// 子系统的ws处理
export function subWS(tarInfo, data, dataDesc, callback) {
	let wsSocket;
	let req = reqConfig.req[tarInfo.urlName];
	let that = tarInfo.own ? tarInfo.own : Vue.prototype;
	if (!req || !req.url) {
		that.$message.error(`目标请求:${tarInfo.tarInfo}，还未注册，请到“components/page/SubSystem/domain/subReqDomain.js”文件进行注册...`);
		return;
	}
	if (dataDesc && typeof(dataDesc) === 'function') {
		// 处理请求说明初期，容错用，处理好dataDesc后移除该部分 2022-03-28
		callback = dataDesc;
		dataDesc = undefined;
	}
	let url = req.url;
	let params = {
		menu: tarInfo.pageName,
		actionCode: tarInfo.urlName,
		apiname: req.desc,
		projectCode: reqConfig.proCode,
		url: url,
		method: req.method,
		paramMap: data,
	};
	if (tst_sub_req && reqParamsDesc[tarInfo.urlName]) { // 开发测试用
		tstBaseTemp(tarInfo, dataDesc, params, req);
		return;
	}
	url = that.baseURL + reqConfig.url;
	let code = 0;
	that.$postNoQS(url, params).then((res) => {
		code = res.code;
		console.log("res.code",code);
		if (res.code === 4002) {
			// TODO: 需要记录到审核的请求
			console.log(` need approval ... `, req, params);
			let reqDesc = req.desc;
			let temp = '';
			if (res.object && res.object.operateAction) {
				reqDesc = res.object.operateAction;
				temp = res.object.operationDesc;
			}
			that.$message.warning(`需要被审核的操作:${reqDesc}`);
			if (tarInfo.own) {
				let operDesc = reqParamsDesc.replaceTemp(tarInfo.urlName, dataDesc, temp);
				let hasErr = true;
				if (typeof(operDesc) === 'string') {
					operDesc = [operDesc];
					hasErr = false;
				}
				params.operDesc = operDesc;
				const upParams = {
					pageName: tarInfo.pageName,
					apiName: reqDesc,
					reqInfo: req,
					params: params,
					hasErr: hasErr,
				};
				if (res.object) {
					let obj = res.object;
					if (typeof(obj) === 'string') {
						if (obj.startsWith('{') && obj.endsWith('}')) {
							obj = JSON.parse(obj);
						}
					}
					upParams.bakData = obj;
				}
				tarInfo.own.$emit('compreEvent', 'approval', upParams);
			}
		}else if(res.code === 4099){
			let paramObj = data;
			wsSocket = getSocket(getWsUrl(), paramObj, req.url, (data) => {
				try {
					data && callback && callback(data)
				} catch (e) {
					console.log(e)
				}
			});
		}
	}).catch((err) => {
		console.log(err)
	});
} // subWS
/**
 * 得到基础url
 * @param {*} ws
 */
function getBaseUrl(ws) {
	let baseUrl = window.location.protocol;
	if (ws) {
		baseUrl = baseUrl === 'https:' ? 'wss:' : 'ws:';
	}
	switch (process.env.NODE_ENV) {
		case "development":
			if (ws) {
				baseUrl += '//172.31.175.201:18069';
			} else {
				baseUrl += '//' + window.location.host + '/api/domain2';
			}
			break;
		case "ceshi":
			baseUrl += '//dev.itcom888.com/api/domain2';
			break;
		case "production":
			baseUrl += '//c.zfit999.com/api/domain2';
			break;
		default:
			return '';
	}
	return baseUrl;
}

/**
 * 与域名系统的直接请求
 * @param {*} tarInfo
 * @param {*} params
 * @param {*} method
 * @returns
 */
export function domainReq(tarInfo, params, method) {
	let req = reqConfig.req[tarInfo.urlName];
	let that = tarInfo.own ? tarInfo.own : Vue.prototype;
	if (!req || !req.url) {
		that.$message.error(`目标请求:${tarInfo.tarInfo}，还未注册，请到“components/page/SubSystem/domain/subReqDomain.js”文件进行注册...`);
		return;
	}
	if (!method) {
		method = 'get';
	}
	// let baseUrl = '';
	// switch (process.env.NODE_ENV) {
	// 	case "development":
	// 		baseUrl = window.location.protocol + '//' + window.location.host + '/api/domain2';
	// 		break;
	// 	case "ceshi":
	// 		baseUrl = 'https://dev.itcom888.com/api/domain2';
	// 		break;
	// 	case "production":
	// 		baseUrl = 'https://c.zfit999.com/api/domain2';
	// 		break;
	// 	default:
	// 		return;
	// }
	let baseUrl = getBaseUrl();
	if (!baseUrl) {
		return new Promise((resolve, reject) => {
			reject('基础配置存在问题 ... ');
		});
	}
	const url = baseUrl + req.url;
	return new Promise((resolve, reject) => {
		that['$' + method](url, params).then((res) => {
			resolve(res);
		}).catch((res)=>{
			reject(res);
		});
	});
}
/**
 * 上传文件
 */
export function domainUpload(tarInfo, params) {
	let req = reqConfig.req[tarInfo.urlName];
	let that = tarInfo.own ? tarInfo.own : Vue.prototype;
	if (!req || !req.url) {
		that.$message.error(`目标请求:${tarInfo.tarInfo}，还未注册，请到“components/page/SubSystem/domain/subReqDomain.js”文件进行注册...`);
		return;
	}
	let baseUrl = getBaseUrl();
	if (!baseUrl) {
		return new Promise((resolve, reject) => {
			reject('基础配置存在问题 ... ');
		});
	}
	const url = baseUrl + req.url;
	return new Promise((resolve, reject) => {
		that['$' + method](url, params).then((res) => {
			resolve(res);
		}).catch((res)=>{
			reject(res);
		});
	});
}
/**
 * 与域名系统的直接ws请求
 * @param {*} tarInfo
 * @param {*} params
 * @param {*} callback
 * @returns
 */
export function domainWs(tarInfo, params, callback) {
	let req = reqConfig.req[tarInfo.urlName];
	let that = tarInfo.own ? tarInfo.own : Vue.prototype;
	if (!req || !req.url) {
		that.$message.error(`目标请求:${tarInfo.tarInfo}，还未注册，请到“components/page/SubSystem/domain/subReqDomain.js”文件进行注册...`);
		return;
	}
	// let baseUrl = '';
	// switch (process.env.NODE_ENV) {
	// 	case "development":
	// 		baseUrl = (window.location.protocol === 'https:' ? 'wss' : 'ws') + '://172.31.175.201:18051';
	// 		break;
	// 	case "ceshi":
	// 		baseUrl = (window.location.protocol === 'https:' ? 'wss' : 'ws') + '://dev.itcom888.com/api/domain2';
	// 		break;
	// 	case "production":
	// 		baseUrl = (window.location.protocol === 'https:' ? 'wss' : 'ws') + '://c.zfit999.com/api/domain2';
	// 		break;
	// 	default:
	// 		return;
	// }
	let baseUrl = getBaseUrl('ws');
	if (!baseUrl) {
		callback('', '基础配置存在问题 ... ');
		return;
	}
	const url = baseUrl + req.url;
	let socket;
	console.log(` getSocket url [${url}]`);
	// return;
	socket = new WebSocket(url);
	let tid = new Date().getTime();
	if (params && params.wsts) {
		tid = params.wsts;
		delete params.wsts;
	}
	socket.onopen = function (a, b, c ) {
		console.log(' open -> Socket 已打开');
		// socket.send(params);
	};
	let count = 0;
	// 获得消息事件
	socket.onmessage = function (msg) {
		let info = msg.data
		console.log(` bak ws data : [${JSON.stringify(msg)}] ... `);
		if (info === 'ok') {
			// socket.send(params);
			if (count === 0) {
				let actions = params ? params : {};
				actions.token = getToken();
				actions.ts = tid;
				socket.send(JSON.stringify(actions));
				count++;
			}
			return;
		} else if (info === 'over') {
			// socket.close();
			return;
		}
		if (info && typeof(info) === 'string') {
			if ((info.startsWith('{') && info.endsWith('}')) || (info.startsWith('[') && info.endsWith(']'))) {
				info = JSON.parse(info);
			}
		}
		callback(info);
	};
	// 关闭事件
	socket.onclose = (ev) => {
		console.log(` error -> close ... `);
		console.log(ev);
		callback('', ev);
	};
	// 发生了错误事件
	socket.onerror = function (ev) {
		console.log(' error -> Socket 发生了错误 ... ');
		callback('', ev);
	};
}

/**
 * 得到与sso基础url
 */
function getBaseSsoUrl() {
	let baseUrl = window.location.protocol;
	switch (process.env.NODE_ENV) {
		case "development":
			baseUrl += '//' + window.location.host + '/api/sso';
			break;
		case "ceshi":
			baseUrl += '//dev.itcom888.com/api/sso';
			break;
		case "production":
			baseUrl += '//c.zfit999.com/api/sso';
			break;
		default:
			return '';
	}
	return baseUrl;
}
/**
 * 与sso的直接请求
 * @param {*} tarInfo
 * @param {*} params
 * @param {*} method
 * @returns
 */
export function ssoReq(tarInfo, params, method) {
	let req = reqConfig.req[tarInfo.urlName];
	let that = tarInfo.own ? tarInfo.own : Vue.prototype;
	if (!req || !req.url) {
		that.$message.error(`目标请求:${tarInfo.tarInfo}，还未注册，请到“components/page/SubSystem/domain/subReqDomain.js”文件进行注册...`);
		return;
	}
	if (!method) {
		method = 'get';
	}
	let baseUrl = getBaseSsoUrl();
	if (!baseUrl) {
		return new Promise((resolve, reject) => {
			reject('基础配置存在问题 ... ');
		});
	}
	const url = baseUrl + req.url;
	return new Promise((resolve, reject) => {
		that['$' + method](url, params).then((res) => {
			resolve(res);
		}).catch((res)=>{
			reject(res);
		});
	});
}

export default subReq;

export let reqParams = reqParamsDesc;
