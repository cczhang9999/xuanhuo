import Cookies from "js-cookie";
import config from "./baseUrl";
// console.log(config.TokenKey)
// let ssoUrl;
// if (process.env.NODE_ENV == 'development') {
//   ssoUrl = '172.18.15.94'
// } else if (process.env.NODE_ENV == 'ceshi') {
//   ssoUrl = '172.18.15.94'`
// } else {
//   ssoUrl = '172.18.15.94'
// }

export function getToken() {
  const token = Cookies.get(config.TokenKey);
  if (token) return token;
  else return false;
}

export function setToken(token) {
  return Cookies.set(config.TokenKey, token);
}

export function removeToken() {
  Cookies.remove(config.TokenKey, {
    domain: config.domainUrl,
  });
  return;
}
