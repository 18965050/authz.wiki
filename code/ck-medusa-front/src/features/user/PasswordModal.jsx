import React, {PropTypes} from "react";
import {Alert, Modal, Form, Input, Row, Col, Select, message} from "antd";
import _ from "lodash";

const Option = Select.Option;
const FormItem = Form.Item;
const formItemLayout = {
  labelCol: {
    xs: {span: 24},
    sm: {span: 6}
  },
  wrapperCol: {
    xs: {span: 24},
    sm: {span: 15}
  }
};
const AUTH_LEVEL = ['JDBC认证', 'JDBC+LDAP认证', 'JDBC+LDAP+KEY认证'];
const AUTH_LEVEL_JDBC = 1;

class PasswordModal extends React.Component {
  static propTypes = {};

  state = {
    currentRecord: {},
    record: {
      loginname: undefined,
      authLevel: undefined,
      password: undefined,
      wno: undefined,
      name: undefined,
    },
    confirmDirty: false,
    autoCompleteResult: []
  };

  componentWillReceiveProps(nextProps) {
    if (this.props.edit !== nextProps.edit) {
      if (nextProps.edit.record) {
        this.setState({
          currentRecord: nextProps.edit.record,
          record: {
            loginname: nextProps.edit.record.loginname,
            authLevel: nextProps.edit.record.authLevel,
            password: nextProps.edit.record.password,
            wno: nextProps.edit.record.wno,
            name: nextProps.edit.record.name,
          }
        });
      }

    }
  }

  onChange = (key, value) => {
    let temp = this.state.currentRecord;
    temp[key] = value;
    this.setState({
      currentRecord: temp
    });
  };

  onOk = (e) => {
    e.preventDefault();

    const {edit} = this.props.user;

    let authLevel;
    if (edit.record) {
      authLevel = edit.record.authLevel;
    }

    if (authLevel !== AUTH_LEVEL_JDBC) {
      message.error('当前选择的认证方式非 JDBC认证 方式，不能提交修改密码信息。', 5);
      return;
    }

    this.props.form.validateFieldsAndScroll((err, values) => {
      if (err) {
        message.error(`表单错误，请核对！！！`, 2.5);
      } else {
        let isChanged = this.isChanged();
        // 什么也没修改，直接关闭编辑窗口
        if (!isChanged) {
          console.log('什么也没修改');
          this.props.form.resetFields();
          this.props.onUserEditPwdChange({pwdVisible: false, record: undefined});
          return;
        }

        if (!_.isNil(this.props.edit.record)) {
          values.userId = this.props.edit.record.userId;
        }
        this.props.onUserEdit(values);
        this.props.form.resetFields();
        setTimeout(() => {
          message.success(`表单提交成功`, 2.5);
          this.props.onUserListSearch(this.props.user.list.filter);
        }, 1000);
        this.props.onUserEditPwdChange({pwdVisible: false});
      }
    });
  };

  onCancel = () => {
    this.props.onUserEditPwdChange({pwdVisible: false, record: undefined});
    this.props.form.resetFields();
  };

  handleConfirmBlur = (e) => {
    const value = e.target.value;
    this.setState({confirmDirty: this.state.confirmDirty || !!value});
  };

  isChanged = () => {
    let isChanged = false;
    let currentRecord = this.state.currentRecord;
    _.forIn(this.state.record, function (value, key) {
      if (!_.isEqual(currentRecord[key], value)) {
        console.log(key + " changed");
        isChanged = true;
      }
    });
    return isChanged;
  };

  checkPassword = (rule, value, callback) => {
    const form = this.props.form;
    if (value && value !== form.getFieldValue('password')) {
      callback('您输入的密码和确认密码不一致');
    } else {
      callback();
    }
  };

  checkConfirm = (rule, value, callback) => {
    const form = this.props.form;
    if (value && this.state.confirmDirty) {
      form.validateFields(['confirm'], {force: true});
    }
    callback();
  };

  render() {
    const {getFieldDecorator} = this.props.form;
    const {edit} = this.props.user;

    let name;
    let loginname;
    let authLevel;
    if (edit.record) {
      name = edit.record.name;
      loginname = edit.record.loginname;
      authLevel = edit.record.authLevel;
    }
    return (
      <Modal
        allowClear
        title={`修改 ${name}（登录名：${loginname}） 的密码`}
        visible={ edit.pwdVisible }
        width={800}
        maskClosable={false}
        onOk={this.onOk}
        onCancel={this.onCancel}
      >
        <Alert message="注意" type="warning" showIcon
               description="只能修改 JDBC认证 方式的登录密码。"/>
        <br />
        <Form>
          <Row gutter={40}>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="认证方式"
              >
                {getFieldDecorator('authLevel', {
                  rules: [{
                    required: true, message: '请选择认证方式',
                  }],
                  initialValue: _.isNil(edit.record) ? undefined : _.toString(edit.record.authLevel)
                })(
                  <Select
                    placeholder="请选择认证方式"
                    onChange={ value => this.onChange('authLevel', _.toNumber(value))}
                  >
                    <Option value="1">{AUTH_LEVEL[0]}</Option>
                    <Option value="2">{AUTH_LEVEL[1]}</Option>
                    <Option value="3">{AUTH_LEVEL[2]}</Option>
                  </Select>
                )}
              </FormItem>
            </Col>
            <Col span={12}/>
          </Row>

          <Row gutter={40}>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="密码"
                hasFeedback
              >
                {getFieldDecorator('password', {
                  rules: [{
                    required: true, message: '请输入您的密码',
                  }, {
                    validator: this.checkConfirm,
                  }],
                  initialValue: _.isNil(edit.record) ? '' : edit.record.password
                })(
                  <Input type="password" disabled={authLevel === 1 ? false : true}
                         onChange={ e => this.onChange('password', e.target.value)}/>
                )}
              </FormItem>
            </Col>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="确认密码"
                hasFeedback
              >
                {getFieldDecorator('confirm', {
                  rules: [{
                    required: true, message: '请确认您的密码'
                  }, {
                    validator: this.checkPassword
                  }],
                  initialValue: _.isNil(edit.record) ? '' : edit.record.password
                })(
                  <Input type="password" disabled={authLevel === 1 ? false : true}
                         onBlur={ this.handleConfirmBlur}/>
                )}
              </FormItem>

            </Col>
          </Row>
        </Form>
      </Modal>
    );
  }
}
const WrappedPasswordModal = Form.create()(PasswordModal);
export default WrappedPasswordModal;
