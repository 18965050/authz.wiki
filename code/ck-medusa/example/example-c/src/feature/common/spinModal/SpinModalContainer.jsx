import React, { PropTypes } from 'react';
import { connect } from 'react-redux';
import { SpinModal } from '@xyz/antdx';

import { modalSelector } from './spinModalSelectors';
import { SM_DEFAULT_TYPE } from './componentsTypes';

class SpinModalContainer extends React.Component {

  static propTypes = {
    conf: PropTypes.object,
    defaultVisible: PropTypes.bool,
  };

  static defaultProps = {
    defaultVisible: true,
  };

  render() {
    return (<SpinModal visible={this.props.defaultVisible} {...this.props.conf} {...this.props} />);
  }
}

function mapStateToProps(state, props) {
  return {
    conf: modalSelector(state, props),
  };
}

SpinModalContainer = connect(mapStateToProps)(SpinModalContainer);

// 在 mapStateToProps 之前就保证 type 设置
SpinModalContainer.propTypes = {
  spinModalType: PropTypes.string,
};
SpinModalContainer.defaultProps = {
  spinModalType: SM_DEFAULT_TYPE, // 不传则默认类juh型
};

export default SpinModalContainer;
