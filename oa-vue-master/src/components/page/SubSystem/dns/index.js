import EntryPage from './EntryPageDns';
// console.log(` in [dns index] ... `);
// /**
//  * 已经被加载的页面对象缓存
//  */
// const pageCache = {};
// const subDomain = {
// 	pageName: '这里是对抗系统',
// 	defPath: '/dns_domain_port',
// 	getPage(path) {
// 		if (pageCach[path]) {
// 			return ;
// 		}
// 	},
// };

EntryPage.install = function(Vue) {
	console.log(` install component in [dns index] [${EntryPage.name}] ...`);
	Vue.component(EntryPage.name, EntryPage);
};

// console.log(` out [dns index] ... `);
export default EntryPage;
