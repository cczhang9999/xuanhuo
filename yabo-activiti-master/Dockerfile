FROM harbor.zfit888.com/ywcw-base/maven:3.5-jdk-8-alpine as build-stage

COPY . /var/www/yabo-activiti/
WORKDIR /var/www/yabo-activiti/

RUN mvn clean package -Dmaven.test.skip=true -Dmaven.build.dir=target/
RUN ls -l /var/www/yabo-activiti/target/


FROM harbor.zfit888.com/ywcw-base/openjdk:8u212-jre
ADD /mswfonts.tar /usr/share/fonts/
CMD ["fc-cache", "-fv"]
COPY --from=build-stage /var/www/yabo-activiti/target/yabo-activiti-0.0.1-SNAPSHOT.jar /app.jar
