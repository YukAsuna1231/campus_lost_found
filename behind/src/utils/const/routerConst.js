export const admin = [
    {
        path: '/personalCenter',
        name: 'PersonalCenter',
        meta: {
            title: '个人中心',
            isShow: true,
            icon: 'UserOutlined',
        },
    },
    {
        path: '/changePassword',
        name: 'ChangePassword',
        icon: 'SettingOutlined',
        meta: {
            title: '修改密码',
            isShow: true,
            icon: 'KeyOutlined',
            parentTitle: '系统管理',
        },
    },
    {
        path: '/swiperManage',
        name: 'SwiperManage',
        icon: 'SettingOutlined',
        meta: {
            title: '轮播图管理',
            isShow: true,
            icon: 'PictureOutlined',
            parentTitle: '系统管理',
        },
    },
    {
        path: '/aboutUs',
        name: 'AboutUs',
        icon: 'SettingOutlined',
        meta: {
            title: '关于我们',
            isShow: true,
            icon: 'ExclamationCircleOutlined',
            parentTitle: '系统管理',
        },
    },
    {
        path: '/userList',
        name: 'UserList',
        icon: 'TeamOutlined',
        meta: {
            title: '用户列表',
            isShow: true,
            icon: 'UserAddOutlined',
            parentTitle: '用户管理',
        },
    },
    {
        path: '/announcementCreate',
        name: 'AnnouncementCreate',
        icon: 'SoundOutlined',
        meta: {
            title: '发布公告',
            isShow: true,
            parentTitle: '公告管理',
            icon: 'SoundOutlined',
        },
    },
    {
        path: '/announcementList',
        name: 'AnnouncementList',
        icon: 'SoundOutlined',
        meta: {
            title: '公告列表',
            isShow: true,
            icon: 'SoundOutlined',
            parentTitle: '公告管理',
        },
    },
    {
        path: '/lostpropertyinformationCreate',
        name: 'LostpropertyinformationCreate',
        icon: 'BarsOutlined',
        meta: {
            title: '录入失物信息',
            isShow: true,
            icon: 'PlusOutlined',
            parentTitle: '失物信息管理',
        },
        configName: 'details',
    },
    {
        path: '/lostpropertyinformationList',
        name: 'LostpropertyinformationList',
        icon: 'BarsOutlined',
        meta: {
            title: '失物信息列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '失物信息管理',
        },
    },
    {
        path: '/claimtheitemList',
        name: 'ClaimtheitemList',
        icon: 'BarsOutlined',
        meta: {
            title: '拾物列表',
            isShow: true,
            icon: 'MenuOutlined',
            parentTitle: '拾物管理',
        },
    },
    {
        path: '/categoriesList',
        name: 'CategoriesList',
        icon: 'BookOutlined',
        meta: {
            title: '话题列表',
            isShow: true,
            icon: 'BookOutlined',
            parentTitle: '帖子管理',
        },
    },
    {
        path: '/postsCreate',
        name: 'PostsCreate',
        icon: 'BookOutlined',
        meta: {
            title: '发布帖子',
            isShow: true,
            icon: 'BookOutlined',
            parentTitle: '帖子管理',
        },
    },
    {
        path: '/postsList',
        name: 'PostsList',
        icon: 'BookOutlined',
        meta: {
            title: '帖子列表',
            isShow: true,
            icon: 'BookOutlined',
            parentTitle: '帖子管理',
        },
    },
    {
        path: '/customerService',
        name: 'CustomerService',
        icon: 'CommentOutlined',
        meta: {
            title: '客服',
            isShow: true,
            icon: 'CommentOutlined',
            parentTitle: '客服管理',
        },
    },
    {
        path: '/visualization',
        name: 'Visualization',
        icon: 'BarChartOutlined',
        meta: {
            title: '可视化',
            isShow: true,
            icon: 'BarChartOutlined',
            parentTitle: '可视化',
        },
    },
];

export default {
    admin,
};
