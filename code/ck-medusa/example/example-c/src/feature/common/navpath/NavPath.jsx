import React, { PropTypes } from 'react';
import { Link } from 'react-router';
import _ from 'lodash';

import { Breadcrumb } from 'antd';
import { connect } from 'react-redux';
import './NavPath.less';

import { pathnameSelector } from '../redux/routerSelectors';

class NavPath extends React.Component {

  static defaultProps = {
    pathName: '',
  };

  static propTypes = {
    pathName: PropTypes.string,
  };

  render() {
    const navObj = {
      '/': { name: '首页', link: true },
      '/product': { name: '产品模块' },
      '/product/base': { name: '基础产品', link: true, href: '/product/base/list' },
      '/product/base/list': { name: '产品列表', link: true },
      '/product/base/detail': { name: '详情' },
      '/product/base/new': { name: '新建' },
      '/product/base/new/one': { name: '基本信息' },
      '/product/base/new/two': { name: '动态属性' },
      '/product/base/new/three': { name: '试算产品价格' },
      '/product/base/edit': { name: '编辑' },
      '/product/base/edit/one': { name: '基本信息' },
      '/product/base/edit/two,': { name: '编辑动态属性' },
      '/product/base/edit/three': { name: '试算产品价格' },
      '/product/pack': { name: '包装产品', link: true, href: '/product/pack/list' },
      '/product/pack/list': { name: '包装产品列表', link: true },
      '/product/pack/detail': { name: '详情' },
      '/product/pack/new': { name: '新建' },
      '/product/pack/new/one': { name: '基本信息' },
      '/product/pack/new/two': { name: '动态属性' },
      '/product/pack/edit': { name: '编辑' },
      '/product/pack/edit/one': { name: '填写基本信息' },
      '/product/pack/edit/two': { name: '动态属性' },
      '/product/relate': { name: '关联产品', link: true, href: '/product/relate/list' },
      '/product/relate/list': { name: '关联产品列表', link: true },
      '/product/relate/new': { name: '新建关联产品' },
      '/product/relate/edit': { name: '修改关联产品' },
      '/others': { name: '其他', link: true },
      '/others/trial': { name: '试算测试', link: true },
      '/others/move': { name: '基础产品属性对接', link: true },
    };
    const { pathName } = this.props;
    const pathArray = _.castArray(_.split(pathName, '/'));
    const breads = [];
    if (pathName.length > 1) {
      _.reduce(pathArray, (pre, item, index) => {
        const path = `${pre}/${item}`;
        const breadInfo = navObj[path];
        if (!_.isUndefined(breadInfo)) {
          const href = breadInfo.link ? breadInfo.href || path : null;
          breads.push(
            <Breadcrumb.Item key={`bc-${index + 1}`}>
              { href ? (<Link to={href}>{breadInfo.name}</Link>) : breadInfo.name}
            </Breadcrumb.Item>
          );
        }
        return path;
      });
    }
    return (
      <div className="ant-layout-breadcrumb">
        <Breadcrumb separator=">">
          <Breadcrumb.Item key="bc-0"><Link to="/home">首页</Link></Breadcrumb.Item>
          {breads}
        </Breadcrumb>
      </div>
    );
  }
}

function mapStateToProps(state, props) {
  return {
    pathName: pathnameSelector(state, props),
  };
}

export default connect(mapStateToProps)(NavPath);
