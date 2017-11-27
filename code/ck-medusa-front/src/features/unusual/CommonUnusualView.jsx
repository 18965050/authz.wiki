/* eslint-disable react/prop-types */
/**
 * Error 类页面公共部分
 */
import React from 'react';

import './commonUnusual.less';

export default class CommonUnusualView extends React.Component {

  render() {
    return (
      <div className="commonErrorPage">
        <section className="errorContent">
          {this.props.children}
        </section>
      </div>
    );
  }
}
