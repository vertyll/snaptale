ARG NODE_IMAGE=node:26-alpine
ARG NGINX_IMAGE=nginx:mainline-alpine

FROM ${NODE_IMAGE} AS build
WORKDIR /workspace
RUN npm install --global corepack@0.36.0 && corepack enable
COPY package.json pnpm-lock.yaml pnpm-workspace.yaml .npmrc ./
RUN --mount=type=cache,target=/root/.local/share/pnpm/store \
    --mount=type=secret,id=npmrc,target=/root/.npmrc,required=true \
    pnpm install --frozen-lockfile
COPY . .
RUN pnpm run build

FROM ${NGINX_IMAGE} AS runtime
COPY nginx/ /etc/nginx/
COPY --from=build /workspace/dist/snaptale/browser /usr/share/nginx/html
RUN mkdir -p /var/cache/nginx /var/run/nginx \
    && chown -R nginx:nginx /var/cache/nginx /var/run/nginx /etc/nginx/conf.d
USER nginx
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
    CMD wget -q -O /dev/null http://127.0.0.1:8080/health || exit 1
