import Vue from "vue";
import { get } from "js/ajax";

const currVer = API_CONFIG.MY_VERSION ? API_CONFIG.MY_VERSION : '';

const ver = {
	/**
	 * ���Ի�ȡ���°汾��
	 */
	tryVer() {
		if (!currVer) {
			// console.log(`no ver ... `);
			return;
		}
		// console.log(` curr ver [${currVer}] ... `);
		let url = '/ver.html';
		// �õ�����汾��
		let canRef = false;
		if (process.env.NODE_ENV === 'development') {
			// ��������
			// console.log(` curr ver ���� ... `);
			return;
		} else if (process.env.NODE_ENV === 'ceshi') {
			// ���Ի���
			// console.log(` curr ver ���� ... `);
		} else {
			// ��ʽ����
			// console.log(` curr ver ��ʽ ... `);
			canRef = true;
		}
		url += `?${new Date().getTime()}`;
		get(url).then((res) => {
			// console.log(` web ver [${url}] bak `, res);
			res = res + '';
			let sInd = res.indexOf('<body>');
			if (sInd !== -1) {
				let eInd = res.indexOf('</body>', sInd);
				if (eInd !== -1) {
					const wVer = res.substring(sInd + 6, eInd);
					console.log(` bak web ver [${wVer}] ... `);
					if (currVer !== wVer) {
						// �汾��ͬ�����е�������׼��ˢ��ҳ��
						// console.log(` bak ver Vue.prototype .. `, Vue.prototype);
						// Vue.prototype.$alert('ǰ�˰汾�Ѿ�ˢ��', '�汾�����ʾ', {
						// 	confirmButtonText: 'ˢ�µ�ǰҳ��',
						// 	callback: action => {
						// 		console.log(` reload page ... `);
						// 		location.reload();
						// 	}
						// });
						if (canRef) {
							// location.reload();
						}
					}
				}
			}
		});
	}
};

export default ver;
