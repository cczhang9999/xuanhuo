import Vue from "vue";
//ssourl 是跳转sso系统的链接 ，分环境跳转
let TokenKey, ssoUrl, authUrl, domainUrl;

// 这里抽时间 把写法改为导入导出的方式，别挂载到 Vue.prototype
const getTenant = () => {
  const { protocol, hostname } = window.location;
  const parts = hostname.split(".");
  const tenant = parts[1];
  return `${protocol}//c.${tenant}.com`;
};

const getSSoUrl = () => {
  const { protocol, hostname } = window.location;
  const parts = hostname.split(".");
  const tenant = parts[1];
  if (process.env.NODE_ENV == "ceshi") {
    return `${protocol}//sso-uat.${tenant}.com`;
  } else if (process.env.NODE_ENV == "production") {
    return `${protocol}//sso.${tenant}.com`;
  }
};

let cPort = undefined;
if (process.env.NODE_ENV === "development") {

  let sear = window.location.search;
  if (sear && sear.length > 4) {
    sear = sear.substring(1);
    let port = "";
    if (sear.startsWith("port=")) {
      let eInd = sear.indexOf("&");
      if (eInd === -1) {
        port = sear.substring(5);
      } else {
        port = sear.substring(5, eInd);
      }
    } else if (sear.indexOf("&port=") !== -1) {
      let sInd = sear.indexOf("&port=");
      let eInd = sear.indexOf("&", sInd + 5);
      if (eInd === -1) {
        port = sear.substring(sInd + 6);
      } else {
        port = sear.substring(sInd + 6, eInd);
      }
    }
    if (port) {
      // Vue.prototype.$cport = port;
      cPort = port;
    }
  }
}
const { protocol, hostname } = window.location;
const parts = hostname.split(".");
const tenant = parts[1];
switch (process.env.NODE_ENV) {

  case "development":
    // Vue.prototype.angularUrl = "http://172.18.36.82:8888/"
    // Vue.prototype.baseURL = 'http://172.18.36.82:8080';
    // Vue.prototype.angularUrl = "https://flow-dev.itcom888.com/ang/";
    if (cPort) {
      Vue.prototype.angularUrl = `http://172.31.175.201:${cPort}`;
      Vue.prototype.baseURL = `http://172.31.175.201:${cPort}`;
    } else {
      Vue.prototype.angularUrl = "http://172.30.82.25:30080/"; // 流程编辑器--画图流程
      // Vue.prototype.baseURL = 'https://test.flow.itcom888.com/api';
      // Vue.prototype.baseURL = "https://flow-dev.itcom888.com";
      // Vue.prototype.baseURL = "https://flow.itcom888.com/api";
      // Vue.prototype.baseURL = 'http://172.31.175.201:8065'; // genet
      // Vue.prototype.baseURL = 'http://172.31.175.201:9000', // piking，
      // Vue.prototype.baseURL = 'http://172.31.175.201:28081', // leiz
      // Vue.prototype.baseURL = 'http://172.31.175.201:28082', // leiz3
      // Vue.prototype.baseURL = 'http://172.29.129.183:28081', // leiz 2
      //   Vue.prototype.baseURL = 'http://172.31.140.11:8083'; //
      Vue.prototype.baseURL = ""; // Use the Vue dev-server proxy for local backend requests.
      //   Vue.prototype.baseURL = 'http://172.31.140.11:8087'; //
      //   Vue.prototype.baseURL = 'http://172.31.140.11:8085'; //

      // Vue.prototype.baseURL = 'http://172.31.175.201:8001', // caron 发布
      // Vue.prototype.baseURL = 'http://172.29.129.31:8099', // caron
      // Vue.prototype.baseURL = 'http://172.31.175.201:8088',// haaland
      // Vue.prototype.baseURL = 'http://172.31.175.201:8101',// feller
      // Vue.prototype.baseURL = '';
    }
    Vue.prototype.JumpURL = "https://flow.itcom888.com";
    //私有云申请
    Vue.prototype.privateURL = "https://dev.itcom888.com/api";

    //发布系统
    Vue.prototype.releaseURL = "https://publish-dev.itcom888.com";
    Vue.prototype.releaseURL3 = "https://publish3-dev.itcom888.com"; // add 2022-02-05

    TokenKey = "auth_dev";
    ssoUrl = "http://172.31.140.11:9728";
    ssoUrl = "http://172.31.140.11:5780/";
    authUrl = "";
    domainUrl = "172.31.175.201";
    break;
  case "ceshi": // 注意这里的名字要和步骤二中设置的环境名字对应起来

    Vue.prototype.angularUrl = `${protocol}//flow-uat.${tenant}.com` + "/ang/";
    // Vue.prototype.baseURL = "https://flow-dev.itcom888.com/api";
    // Vue.prototype.baseURL = "https://dev.itcom888.com/api/flow"; // 2022-06-23
    Vue.prototype.baseURL = getTenant() + "/api/flow";

    //私有云申请
    Vue.prototype.privateURL = getTenant() + "/api";

    //发布系统
    Vue.prototype.releaseURL = "https://publish-dev.itcom888.com";
    Vue.prototype.releaseURL3 = "https://publish3-dev.itcom888.com"; // add 2022-02-05

    TokenKey = "auth_ceshi";

    ssoUrl = getSSoUrl()
    authUrl = getTenant();
    domainUrl = ".itcom888.com";
    break;
  case "production":

    Vue.prototype.angularUrl = `${protocol}//flow.${tenant}.com` + "/ang/";
    // Vue.prototype.baseURL = "https://flow.itcom888.com/api";
    Vue.prototype.baseURL = getTenant() + "/api/flow";
    // Vue.prototype.JumpURL = "https://flow.itcom888.com";

    //私有云申请
    Vue.prototype.privateURL = getTenant() + "/api";

    //发布系统
    Vue.prototype.releaseURL = "https://publish.zfit999.com";
    Vue.prototype.releaseURL3 = "https://publish3.zfit999.com"; // add 2022-02-05

    TokenKey = "auth_pro";
    // ssoUrl = "https://sso.itcom888.com";
    ssoUrl = getSSoUrl()
    authUrl = getTenant();
    domainUrl = ".zfit999.com";
    break;
}

export default {
  TokenKey,
  ssoUrl,
  authUrl,
  domainUrl,
};
