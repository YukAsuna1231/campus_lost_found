export default {
    isEmail2: function (s) {
        return /^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/.test(
            s
        );
    },
    isEmail: function (rule, value) {
        let reg = /^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的邮箱");
        } else {
            return Promise.resolve("");
        }
    },
    isEmailNotNull: function (rule, value) {
        let reg = /^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的邮箱");
        } else if (!value) {
            return Promise.reject("请输入邮箱");
        } else {
            return Promise.resolve("");
        }
    },
    isMobile2: function (s) {
        return /^1[0-9]{10}$/.test(s);
    },
    isMobile: function (rule, value) {
        let reg = /^1[0-9]{10}$/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的手机号码");
        } else {
            return Promise.resolve("");
        }
    },
    isMobileNotNull: function (rule, value) {
        let reg = /^1[0-9]{10}$/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的手机号码");
        } else if (!value) {
            return Promise.reject("请输入手机号码");
        } else {
            return Promise.resolve("");
        }
    },
    isPhoneNotNull: (rule, value) => {
        let reg = /^1[3-9]\d{9}$/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的联系方式");
        } else if (!value) {
            return Promise.reject("请输入联系方式");
        } else {
            return Promise.resolve("");
        }
    },
    isURL: function (rule, value) {
        let reg = /^http[s]?:\/\/.*/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的URL地址");
        } else {
            return Promise.resolve("");
        }
    },
    isURLNotNull: function (rule, value) {
        let reg = /^http[s]?:\/\/.*/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的URL地址");
        } else if (!value) {
            return Promise.reject("请输入地址");
        } else {
            return Promise.resolve("");
        }
    },
    isNumber: function (rule, value) {
        let reg =
            /(^-?[+-]?([0-9]*\.?[0-9]+|[0-9]+\.?[0-9]*)([eE][+-]?[0-9]+)?$)|(^$)/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的数字");
        } else {
            return Promise.resolve("");
        }
    },
    isNumberNotNull: function (rule, value) {
        let reg =
            /(^-?[+-]?([0-9]*\.?[0-9]+|[0-9]+\.?[0-9]*)([eE][+-]?[0-9]+)?$)|(^$)/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的数字");
        } else if (!value) {
            return Promise.reject("请输入数字");
        } else {
            return Promise.resolve("");
        }
    },
    isIntNumer: function (rule, value) {
        let reg = /(^-?\d+$)|(^$)/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的整数");
        } else {
            return Promise.resolve("");
        }
    },
    isIntNumerNotNull: function (rule, value) {
        let reg = /(^-?\d+$)|(^$)/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的整数");
        } else if (!value) {
            return Promise.reject("请输入整数");
        } else {
            return Promise.resolve("");
        }
    },
    isIdCard: function (rule, value) {
        let reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的身份证");
        } else {
            return Promise.resolve("");
        }
    },
    isIdCardNotNull: function (rule, value) {
        let reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
        if (value && reg.test(value) === false) {
            return Promise.reject("请输入正确的身份证");
        } else if (!value) {
            return Promise.reject("请输入身份证");
        } else {
            return Promise.resolve("");
        }
    },
    loginName: (rule, value, callback) => {
        const reg = /^[a-zA-Z0-9]{6,16}$/;
        if (!reg.test(value)) {
            callback("只能为大小写字母和数字,6-16位字符");
        } else {
            callback();
        }
    },
    realName: (rule, value, callback) => {
        const reg = /^[\u4e00-\u9fa5]{2,10}$/;
        if (!reg.test(value)) {
            callback("姓名只能为汉字,长度2-10");
        } else {
            callback();
        }
    },
    nickName: (rule, value, callback) => {
        const reg = /^[\u4E00-\u9FA5a-zA-Z0-9]{2,16}$/;
        if (!reg.test(value)) {
            callback("只能填写中文英文数字，长度2-16");
        } else {
            callback();
        }
    },

    chEnNO: (rule, value, callback) => {
        const reg = /^[\u4E00-\u9FA5a-zA-Z0-9]*$/;
        if (!reg.test(value)) {
            callback("只能填写中文英文数字");
        } else {
            callback();
        }
    },
    password: (rule, value, callback) => {
        const reg = /^(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,16}$/;
        if (!reg.test(value)) {
            callback("密码至少包含数字和英文，长度6-16");
        } else {
            callback();
        }
    },
    password_null: (rule, value, callback) => {
        const reg = /^((?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{6,16})|$/;
        if (!reg.test(value)) {
            callback("密码至少包含数字和英文长度6-16,可以为空");
        } else {
            callback();
        }
    },
    phoneortel: (rule, value, callback) => {
        const reg = /^1(3|4|5|6|7|8|9)\d{9}$/;
        const reg1 = /^([0-9]{3,4}-)?[0-9]{7,8}$/;
        if (!reg.test(value) && !reg1.test(value)) {
            callback("请输入正确的手机号或固定电话号码");
        } else {
            callback();
        }
    },
    phoneortelorempty: (rule, value, callback) => {
        const reg = /^1(3|4|5|6|7|8|9)\d{9}$/;
        const reg1 = /^([0-9]{3,4}-)?[0-9]{7,8}$/;
        if (value && !reg.test(value) && !reg1.test(value)) {
            callback("请输入正确的手机号或固定电话号码");
        } else {
            callback();
        }
    },
    mobile: (rule, value, callback) => {
        const reg = /^1(3|4|5|6|7|8|9)\d{9}$/;
        if (!reg.test(value)) {
            callback("请输入正确的手机号码");
        } else {
            callback();
        }
    },
    chEnNOLine: (rule, value, callback) => {
        const reg = /^[\u4E00-\u9FA5a-zA-Z0-9_]*$/;
        if (!reg.test(value)) {
            callback("只能填写中文英文数字和下划线");
        } else {
            callback();
        }
    },
    remark: (rule, value, callback) => {
        const reg = /^( |[\u4E00-\u9FA5a-zA-Z0-9]|(\\s))*$/;
        if (!reg.test(value)) {
            callback("禁止输入特殊字符可为空");
        } else {
            callback();
        }
    },
    enNOLine: (rule, value, callback) => {
        const reg = /^[a-zA-Z0-9_]*$/;
        if (!reg.test(value)) {
            callback("只能填写英文数字下划线");
        } else {
            callback();
        }
    },

    enNO: (rule, value, callback) => {
        const reg = /^[a-zA-Z0-9]*$/;
        if (!reg.test(value)) {
            callback("只能填写英文数字");
        } else {
            callback();
        }
    },

    chEnNOLinePoint: (rule, value, callback) => {
        const reg = /^[a-zA-Z0-9_\-.]*$/;
        if (!reg.test(value)) {
            callback("只能填写英文数字下划线和点");
        } else {
            callback();
        }
    },
    abcABC: (rule, value, callback) => {
        const reg = /^[a-zA-Z]*$/;
        if (!reg.test(value)) {
            callback("只能填写英文字母");
        } else {
            callback();
        }
    },

    abcABC_null: (rule, value, callback) => {
        const reg = /^[a-zA-Z]{0,50}$/;
        if (!reg.test(value)) {
            callback("只能填写英文字母,可不填");
        } else {
            callback();
        }
    },
    smsSign: (rule, value, callback) => {
        const reg = /^[\u4E00-\u9FA5a-zA-Z0-9_【】]*$/;
        if (!reg.test(value)) {
            callback("只能填写中文英文数字下划线和【】");
        } else {
            callback();
        }
    },
    certId: (rule, value, callback) => {
        const reg = /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/;
        if (!reg.test(value)) {
            callback("身份证号长度15或18位");
        } else {
            callback();
        }
    },
    moneyorempty: (rule, value, callback) => {
        const reg = /^(?:\d{1,8}|\d{1,3}(?:,\d{3})+)?(?:\.\d{1,2})?$/;
        if (value && !reg.test(value)) {
            callback("只能输入非零的正整数,,长度1-8位");
        } else {
            callback();
        }
    },
    money: (rule, value, callback) => {
        const reg = /^(?:\d{1,8}|\d{1,3}(?:,\d{3})+)?(?:\.\d{1,2})?$/;
        if (!reg.test(value)) {
            callback("只能输入非零的正整数,,长度1-8位");
        } else {
            callback();
        }
    },
    number: (rule, value, callback) => {
        const reg = /^(?!0+(?:\.0+)?$)(?:[1-9]\d*|0)(?:\.\d{1,2})?$/;
        if (!reg.test(value)) {
            callback("只能输入非零的正数");
        } else {
            callback();
        }
    },
    floor: (rule, value, callback) => {
        const reg = /^([0-9]{1,3})$/;
        if (!reg.test(value) || parseInt(value) === 0) {
            callback("只能输入1000以内的正整数,长度1-3位");
        } else {
            callback();
        }
    },
    bankCard: (rule, value, callback) => {
        const reg = /^([1-9]{1})(\d{14}|\d{18})$/;
        if (!reg.test(value)) {
            callback("银行卡号只能为15或者19位的数字!");
        } else {
            callback();
        }
    },
};
