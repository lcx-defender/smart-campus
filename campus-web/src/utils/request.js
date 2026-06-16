import axios from 'axios';
import { ElMessage } from 'element-plus';
import { router } from '@/router/index.js';
import { getToken } from '@/utils/token.js';

const SUCCESS_METHODS = ['post', 'put', 'delete'];
const DEFAULT_SUCCESS_MESSAGE = 'success';
const MUTATION_URL_PATTERN = /(add|update|edit|delete|remove|clean|clear|reset|ban|recover|grant|unbind|upload|logout|approve|reject|cancel|lock|unlock|open|close|choose|assign|checkout|change|batchGenerate|execute)/i;
const LOGIN_URL_PATTERN = /^\/loginBy/i;

axios.defaults.headers['Content-Type'] = 'application/json;charset=utf-8';

const service = axios.create({
    baseURL: import.meta.env.VITE_APP_BASE_API,
    timeout: 10000,
});

const shouldShowSuccessMessage = (config, data) => {
    if (config.responseType === 'blob' || config.showSuccess === false || config.silent === true) {
        return false;
    }
    const method = (config.method || '').toLowerCase();
    const url = config.url || '';
    return SUCCESS_METHODS.includes(method)
        && (MUTATION_URL_PATTERN.test(url) || LOGIN_URL_PATTERN.test(url))
        && data.message
        && data.message !== DEFAULT_SUCCESS_MESSAGE;
};

service.interceptors.request.use(
    config => {
        const token = getToken();
        if (token) {
            config.headers.Authorization = token;
        }
        return config;
    },
    error => {
        console.log(error);
        return Promise.reject(error);
    }
);

service.interceptors.response.use(
    result => {
        if (result.config.responseType === 'blob') {
            return result;
        }
        if (result.data.code === 200) {
            if (shouldShowSuccessMessage(result.config, result.data)) {
                ElMessage.success(result.data.message);
            }
            return result.data;
        }
        if (result.data.code === 401) {
            ElMessage.error(result.data.message ? result.data.message : '请重新登录');
            router.push('/login');
            return Promise.reject('请重新登录');
        }
        ElMessage.error(result.data.message ? result.data.message : '服务异常');
        return Promise.reject(result.data);
    },
    err => {
        if (err.code === 'ECONNABORTED') {
            ElMessage.error('请求超时，请稍后再试');
        } else {
            ElMessage.error(err.message ? err.message : '服务异常');
        }
        console.error('错误信息', err);
        return Promise.reject(err);
    }
);

export default service;
