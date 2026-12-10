export const localDemoAuthEnabled =
  process.env.NODE_ENV === "development" &&
  process.env.VUE_APP_LOCAL_DEMO_AUTH === "true";
