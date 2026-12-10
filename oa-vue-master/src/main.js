import Vue from "vue";
import App from "./App.vue";
import "@/utils/rem.js";
import VCharts from "v-charts";
import router from "./router";
import store from "./store/index";
import axios from "axios";
import "js/baseUrl";
import { localDemoAuthEnabled } from "@/utils/localDemoAuth";
import ElementUI from "element-ui";
import VueI18n from "vue-i18n";
import { messages } from "common/i18n";
import "@/icons";

import "viewerjs/dist/viewer.css";
import Viewer from "v-viewer";

import "@/styles/element-variables.scss";
import "@/styles/index.scss";

import "components/common/directives";
import "babel-polyfill";
import moment from "moment";
import gloabl from "@/components/global/global";
import comfig from "@/assets/js/baseUrl";

import VueClipboard from "vue-clipboard2";
import { rsaEncode } from "@/utils/EncryptUtils"; // add 2023-12-25
import qs from "qs";
import VueHighlightJS from "vue-highlightjs";

Vue.use(VueClipboard);
Vue.use(VueHighlightJS);
Vue.use(gloabl);

import {
  get,
  proxy,
  post,
  postNoQS,
  getNowFormatDate,
  Delete,
  put,
  putFormData,
  getdown,
  postdown,
  postUpload,
  getConfCode, // add 2022-05-18
} from "js/ajax";

import VueParticles from "vue-particles";
import DynamicForm from "components/subassembly/index";
import formCreate from "@form-create/element-ui";

import "./permission";

import { getToken, setToken, removeToken } from "./assets/js/auth";
import preventMultiClick from "./utils/directive.js";
Vue.use(preventMultiClick);
Vue.use(VCharts);
Vue.use(Viewer);
Vue.use(formCreate);
Vue.use(DynamicForm);
Vue.config.productionTip = false;
Vue.use(VueI18n);
Vue.use(ElementUI, {
  size: "medium",
});
Vue.use(VueParticles);
Vue.prototype.$axios = axios;
Vue.prototype.$get = get;
Vue.prototype.$proxy = proxy;
Vue.prototype.$getdown = getdown;
Vue.prototype.$postdown = postdown; // add 2021-10-24
Vue.prototype.$post = post;
Vue.prototype.$postUpload = postUpload;
Vue.prototype.$postNoQS = postNoQS;
Vue.prototype.$delete = Delete;
Vue.prototype.$put = put;
Vue.prototype.$putFormData = putFormData;
Vue.prototype.$getNowFormatDate = getNowFormatDate;
Vue.prototype.$moment = moment;
Vue.prototype.$getConfCode = getConfCode; // add 2022-05-18
Vue.prototype.console = console; // add 2022-05-18

Vue.prototype.$copyObject = function (obj) {
  return JSON.parse(JSON.stringify(obj));
};
// const originalPush = router.prototype.push
// router.prototype.push = function push(location) {
//   return originalPush.call(this, location).catch(err => err)
// }

// let _console = {...console}
// console.log = (...args) => {
//   process.env.NODE_ENV === 'development' && _console.log(...args)
// }
if (process.env.NODE_ENV === "production") {
  console.log = (...args) => {
    return;
    process.env.NODE_ENV === "ceshi" && _console.log(...args);
  };
}

let _json = {
  parse: JSON.parse,
};

JSON.parse = function (...jsonStr) {
  // _console.log(`new json parse `, jsosnStr);
  if (!jsonStr) {
    return _json.parse(jsonStr);
  }
  let jStr = jsonStr[0];
  if (jStr) {
    jStr += "";
    for (let sInd = jStr.length - 1; sInd >= 0; sInd--) {
      // console.log(` sInd [${sInd}] [${jStr.charCodeAt(sInd)}] ... `);
      if (jStr.charCodeAt(sInd) === 9 || jStr.charCodeAt(sInd) === 10) {
        jStr = jStr.substring(0, sInd) + jStr.substring(sInd + 1);
      }
    }
  }
  return _json.parse(jStr, jsonStr[1]);
  // return {};
};
const i18n = new VueI18n({
  locale: "zh",
  messages,
});
const service = axios.create({
  // baseURL: process.env.VUE_APP_BASE_API, // url = base url + request url
  // withCredentials: true, // send cookies when cross-domain requests
  // timeout: 50000, // request timeout
  // headers: { 'Content-Type': 'application/json' }
});
//   axios.defaults.timeout = 50000;   //超时响应
const getTenant = () => {
  const { protocol, hostname } = window.location;
  const parts = hostname.split(".");
  const tenant = parts[1];
  return `${protocol}//c.${tenant}.com`;
};
axios.defaults.headers.post["Content-Type"] =
  "application/x-www-form-urlencoded;charset=UTF-8";
/** http request 请求 拦截 */
axios.interceptors.request.use(
  (config) => {
    let token = getToken();
    // console.log(comfig,config,process.env.NODE_ENV,"RISE")
    if (config.url === "/api/sso/v2/auth") {
      config.url = comfig.authUrl + config.url;
    }
    if (token) {
      let url = config.url;
      if (process.env.NODE_ENV == "production") {
        // 非开发环境，数据接口，进行path加密 2023-12-26
        if (url.indexOf("/api/") !== -1) {
          const oldUrl = url;
          let preUrl = getTenant();
          url = url.substring(getTenant().length);
          let oldParams = { ...config.params };
          let params = config.params;
          if (params) {
            let ps = qs.stringify(params);
            if (ps) {
              url += "?" + ps;
            }
            if (process.env.NODE_ENV !== "ceshi") {
              config.params = undefined;
            } else {
              config.params = {
                ...params,
                // e_url_path: url,
              };
            }
          } else {
            if (process.env.NODE_ENV === "ceshi") {
              // if()
              // console.log(comfig,"RISE")
              // config.params = {
              //     e_url_path: url
              // };
            }
          }
          let eUrl = rsaEncode(url);

          if (eUrl === undefined || process.env.NODE_ENV === "ceshi") {
            // 超长情况，不处理 2023-12-27
            // if (config.params && config.params.e_url_path) {
            //   delete options.params.e_url_path;
            // }
            config.params = oldParams;
            config.url = oldUrl;
          } else {
            let nUrl = "/mcrypto/" + eUrl;
            config.url = preUrl + nUrl;
          }
        }
      }

      /** 判断是否存在token，如果存在的话，则每个http header都加上token */
      // config.headers["Authorization-Token-url"] = url.replaceAll('/','='); // 将token设置成请求头
      config.headers["Authorization"] = "bearer " + token; // 将token设置成请求头
      config.headers["Auth-Token"] = token; // 将token设置成请求头
    } else {
      router.push({
        path: "/login",
      });
    }
    return config;
  },
  (err) => {
    return Promise.reject(err);
  }
);

/** http response 响应拦截 */
axios.interceptors.response.use(
  (response) => {
    response.headers = {
      ...response.headers,
    };
    if (response.data.code == 999 || response.data.code == 666) {
      if (localDemoAuthEnabled) {
        return response;
      }
      /** token过期跳转登录页 */
      // removeToken();
      // sessionStorage.removeItem("user");
      // sessionStorage.removeItem("ms_username");
      // sessionStorage.removeItem("hasGetRules");
      // router.push({
      //     path: "/login",
      // });
    } else {
      return response;
    }
  },
  (err) => {
    if (
      err.response &&
      (err.response.status === "401" || err.response.status === 401)
    ) {
      window.location.href = comfig.ssoUrl;
      // router.push({
      //     path: "/login",
      // });
    }
    return Promise.reject(err);
  }
);

Vue.prototype.resetSetItem = function (key, newVal) {
  if (key === "watchStorage") {
    /** 创建一个StorageEvent事件 */
    var newStorageEvent = document.createEvent("StorageEvent");
    const storage = {
      setItem: function (k, val) {
        sessionStorage.setItem(k, val);
        /** 初始化创建的事件 */
        newStorageEvent.initStorageEvent(
          "setItem",
          false,
          false,
          k,
          null,
          val,
          null,
          null
        );
        /** 派发对象 */
        window.dispatchEvent(newStorageEvent);
      },
    };
    return storage.setItem(key, newVal);
  }
};

// router.beforeEach((to, from, next) => {
//     // const role = sessionStorage.getItem('ms_username');
//     let token = getToken('token');
//     debugger
//     if (!token && to.path !== '/login') {
//         next('/login');

//     } else if (to.meta.permission) {
//         // 如果是管理员权限则可进入
//         // role != 'admin' ? next() : next('/403');

//     } else {

//         if (navigator.userAgent.indexOf('MSIE') > -1 && to.path === '/editor') {
//             Vue.prototype.$alert('vue-quill-editor组件不兼容IE10及以下浏览器，请使用更高版本的浏览器查看', '浏览器不兼容通知', {
//                 confirmButtonText: '确定'
//             });
//         } else {
//             next();
//         }
//     }
// })

const app = new Vue({
  router,
  store,
  i18n,
  render: (h) => h(App),
}).$mount("#app");

// 卸载应用
window.unmount = () => {
  app.$destroy();
};
