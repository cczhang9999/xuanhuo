FROM harbor.zfit888.com/ywcw-base/node:12.22.9 as build-stage
# MAINTAINER ElliotXX "https://github.com/elliotxx"

COPY . /var/www/oa-vue/
WORKDIR /var/www/oa-vue/



RUN openssl version
RUN ssh -V
RUN node -v
# RUN npm -v
RUN npm cache clean --force
RUN npm install
RUN npm -v
RUN npm run build
RUN set NODE_OPTIONS=--openssl-legacy-provider

FROM harbor.zfit888.com/ywdev-base/ywdev-nginx:1.30.8-alpine as production-stage
RUN mkdir -p /var/www/oa-vue/dist
COPY --from=build-stage /var/www/oa-vue/dist /var/www/oa-vue/dist

EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
