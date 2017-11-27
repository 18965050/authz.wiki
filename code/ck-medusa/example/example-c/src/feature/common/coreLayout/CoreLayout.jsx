import React, { PropTypes } from 'react';
import { connect } from 'react-redux';
import { BackTop } from '@xyz/antdx';

import NavPath from '../navpath/NavPath';
import Header from '../header/Header';
import Sidebar from '../sidebar/SideBar';
import Footer from '../footer/Footer';

import SpinModalContainer from '../spinModal/SpinModalContainer';

import './CoreLayout.less';

/**
 * 全局核心布局模板
 */
export default class CoreLayout extends React.Component {

  static propTypes = {
    children: PropTypes.element,
  };

  render() {
    const { children } = this.props;

    return (
      <div className="ant-layout-aside">
        <Sidebar {...this.props} />
        <div className="ant-layout-main">
          <Header />
          <NavPath {...this.props} />
          <div className="ant-layout-container">
            <div className="ant-layout-content">
              {children}
            </div>
            <SpinModalContainer defaultVisible={false} />
            <BackTop />
          </div>
          <Footer />
        </div>
      </div>
    );
  }
}
