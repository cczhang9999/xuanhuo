import EntryPage from './EntryPageDomain';
// console.log(` in [domain index] ... `);
// /**
//  * 已经被加载的页面对象缓存
//  */
// const pageCache = {};
// const subDomain = {
// 	pageName: '这里是域名系统',
// 	defPath: '/domain/domainTableList',
// 	getPage(path) {
// 		if (pageCach[path]) {
// 			return ;
// 		}
// 	},
// };

EntryPage.install = function(Vue) {
	console.log(` install component in [domain] [${EntryPage.name}] ...`);
	Vue.component(EntryPage.name, EntryPage);
};

// console.log(` out [domain index] ... `);
export default EntryPage;
