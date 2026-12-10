<template>
	<!-- 仅为简单svg图片 -->
	<div :style="showSvg(url, color)" @click="click"></div>
</template>

<script>
export default {
	name: 'CusSvg',
	props: {
		/**
		 * 1、请将双引号，替换为单引号
		 * 2、默认颜色，请统一使用 fill='#000000' 
		 */
		url: { // ico的名
			type: String,
			default: '',
		},
		color: { // 目标颜色
			type: String,
			default: '#000000', // 黑色
		},
	},
	data() {
		return {
			code: 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/=', // 不可变的索引,
		};
	},
	methods: {
		/**
		 * 来源于网络
		 * https://www.cnblogs.com/eRrsr/p/12297953.html
		 */
		encode (str) { // 加密
			var output = "";
			var chr1, chr2, chr3, enc1, enc2, enc3, enc4;
			var i = 0;
			str = this._utf16to8(str);
			while (i < str.length) {
			chr1 = str.charCodeAt(i++);
			chr2 = str.charCodeAt(i++);
			chr3 = str.charCodeAt(i++);
			enc1 = chr1 >> 2;
			enc2 = ((chr1 & 3) << 4) | (chr2 >> 4);
			enc3 = ((chr2 & 15) << 2) | (chr3 >> 6);
			enc4 = chr3 & 63;
			if (isNaN(chr2)) {
				enc3 = enc4 = 64;
			} else if (isNaN(chr3)) {
				enc4 = 64;
			}
			output = output + this.code.charAt(enc1) + this.code.charAt(enc2) + this.code.charAt(enc3) + this.code.charAt(enc4);
			} return output;
		}, // encode
		/**
		 * 来源于网络
		 */
		_utf16to8: function(str) {
			var out, i, len, c;
			out = "";
			len = str.length;
			for(i = 0; i < len; i++) {
				c = str.charCodeAt(i);
				if ((c >= 0x0001) && (c <= 0x007F)) {
					out += str.charAt(i);
				} else if (c > 0x07FF) {
					out += String.fromCharCode(0xE0 | ((c >> 12) & 0x0F));
					out += String.fromCharCode(0x80 | ((c >> 6) & 0x3F));
					out += String.fromCharCode(0x80 | ((c >> 0) & 0x3F));
				} else {
					out += String.fromCharCode(0xC0 | ((c >> 6) & 0x1F));
					out += String.fromCharCode(0x80 | ((c >> 0) & 0x3F));
				}
			}
			return out;
		}, // _utf16to8
		click () {
          this.$emit('click');
		}, // click
		/**
		 * 显示svg
		 * 2021-12-04
		 */
		showSvg(url, color){
			// console.log(` filters showSvg 1 [${url}] [${color}] ... `);
			if (!url) {
				return '';
			}
			let val = '';
			if (url.startsWith('<svg ')) {
				// 认为是直接的svg
				val = url;
			} else {
				// 非则认为是直接的地址
				return url;
			}
			if (color && color.startsWith('#') && val.indexOf('#000000') !== -1) {
				val = val.replace(/#000000/g, color);
			}
			// console.log(` filters showSvg 3 val [${val}] ... `);
			const b64 = this.encode(val);
			// console.log(` filters showSvg 4 val [${b64}] ... `);
			return `background-image: url(data:image/svg+xml;base64,${b64})`;
		}, // showSvg
	}, // methods
}
</script>