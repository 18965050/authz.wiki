import React from 'react';
import PropTypes from 'prop-types';
import { Layout } from 'antd';

import { Content, Footer, Header, Sidebar } from '../../components';
import './CoreContainer.less';

export default class DashboardLayout extends React.Component {

  static propTypes = {
    children: PropTypes.element,
  };

  render() {
    return (
      <Layout className="ant-layout-has-sider">
        <Sidebar />
        <Layout>
          <Header />
          <Content>
            {this.props.children}
          </Content>
          <Footer />
        </Layout>
      </Layout>
    );
  }
}
