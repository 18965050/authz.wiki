/**
 * Error 类页面公共部分
 */
import React, { PropTypes } from 'react';

import './commonUnusual.less';

export default class CommonErrorView extends React.Component {

  static propTypes = {
    children: PropTypes.element,
  };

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
