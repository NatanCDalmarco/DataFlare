FROM nginx:1.28-alpine
WORKDIR /usr/share/nginx/html

COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY dist ./

EXPOSE 8080

CMD ["nginx", "-g", "daemon off;"]
