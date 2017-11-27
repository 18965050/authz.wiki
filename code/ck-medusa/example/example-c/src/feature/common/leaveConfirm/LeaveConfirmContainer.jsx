/**
 * 离开（跳转）确认
 */
import React, { PropTypes } from 'react';
import _ from 'lodash';
import { push } from 'react-router-redux';
import { withRouter } from 'react-router';
import { connect } from 'react-redux';
import { Modal } from 'antd';

import { needLeaveConfirmSelector } from './leaveConfirmSelectors';

// 确定离开，true 则不会确认，直接闪
let doLeave = false;

/**
 * 弹出确认框
 * @param nextLocation
 * @param options 弹出框选项
 * @returns {function(*)}
 */
function onLeaveConfirm(nextLocation, options = {}) {
  return (dispatch) => {
    const confirmOptions = {
      ...options,
      onOk: () => {
        doLeave = true;
        if (options && _.isFunction(options.onOk)) {
          options.onOk();
        }
        dispatch(push(nextLocation));
      },
    };
    Modal.confirm(confirmOptions);
  };
}

class LeaveConfirmContainer extends React.Component {

  static propTypes = { // 参见 antd Modal.xxx() api
    router: PropTypes.object,
    route: PropTypes.object,
    /* eslint-disable react/no-unused-prop-types */
    title: PropTypes.oneOfType([
      PropTypes.string,
      PropTypes.element,
    ]),
    content: PropTypes.oneOfType([
      PropTypes.string,
      PropTypes.element,
    ]),
    width: PropTypes.oneOfType([
      PropTypes.string,
      PropTypes.number,
    ]),
    iconType: PropTypes.string,
    okText: PropTypes.string,
    cancelText: PropTypes.string,
    onOk: PropTypes.func,
    onCancel: PropTypes.func,
    /* eslint-enable react/no-unused-prop-types */
    needLeaveConfirm: PropTypes.oneOfType([
      PropTypes.func,
      PropTypes.bool,
    ]),
    onLeaveConfirm: PropTypes.func,
  };

  static defaultProps = {
    title: '请确认离开当前页面',
    content: '离开当前页面可能会丢失变动内容，确认离开？',
  };

  componentDidMount() {
    this.props.router.setRouteLeaveHook(this.props.route, this.routerWillLeave);
  }

  shouldComponentUpdate() {
    // 因为组件使用 confirm，所以永远不需要重新渲染
    return false;
  }

  routerWillLeave = (nextLocation) => {
    const needLeaveConfirm = _.isFunction(this.props.needLeaveConfirm) ?
      this.props.needLeaveConfirm(this.props) : !!this.props.needLeaveConfirm;
    if (!doLeave && needLeaveConfirm) {
      // noinspection JSUnresolvedVariable
      this.props.onLeaveConfirm(nextLocation, _.pick(this.props, [
        'title',
        'content',
        'width',
        'iconType',
        'okText',
        'cancelText',
        'onOk',
        'onCancel',
      ]));
      return false;
    }
    doLeave = false;
    return true;
  };

  render() {
    return (<div />);
  }
}

function mapStateToProps(state, props) {
  return {
    // 如果 props 没传，则通过 selector 从全局拿。全局默认为 true
    needLeaveConfirm: !_.isUndefined(props.needLeaveConfirm) ? props.needLeaveConfirm : needLeaveConfirmSelector(state),
  };
}

LeaveConfirmContainer = withRouter(LeaveConfirmContainer);
LeaveConfirmContainer = connect(mapStateToProps, { onLeaveConfirm })(LeaveConfirmContainer);

export default LeaveConfirmContainer;
