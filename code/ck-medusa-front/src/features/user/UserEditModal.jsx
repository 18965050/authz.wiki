import React, { PropTypes } from 'react';
import { Alert, Modal, Form, Input, Radio, Row, Col, Select, TreeSelect, message } from 'antd';
import { getUserList } from '../../api/user';
import _ from 'lodash';

const Option = Select.Option;
const FormItem = Form.Item;
const { TextArea } = Input;
const formItemLayout = {
  labelCol: {
    xs: { span: 24 },
    sm: { span: 6 }
  },
  wrapperCol: {
    xs: { span: 24 },
    sm: { span: 15 }
  }
};
const AUTH_LEVEL = ['JDBC认证', 'JDBC+LDAP认证', 'JDBC+LDAP+KEY认证'];

const getTreeData = (data) => {
  let treeData = [];
  if (_.isArray(data)) {
    data.map((item) => {
      let node;
      if (item.children) {
        node = {
          key: `${item.organizeId}`,
          value: `${item.organizeId}`,
          label: `${item.name}`,
          children: getTreeData(item.children)
        };
      } else {
        node = { key: `${item.organizeId}`, value: `${item.organizeId}`, label: `${item.name}` };
      }
      treeData.push(node);
    })
  }
  return treeData;
};

class UserEditModal extends React.Component {
  static propTypes = {};

  state = {
    currentRecord: {},
    record: {
      loginname: undefined,
      authLevel: undefined,
      password: undefined,
      wno: undefined,
      name: undefined,
      tel: undefined,
      mobile: undefined,
      email: undefined,
      organizeId: undefined,
      bak: undefined,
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
            tel: nextProps.edit.record.tel,
            mobile: nextProps.edit.record.mobile,
            email: nextProps.edit.record.email,
            organizeId: nextProps.edit.record.organizeId,
            bak: nextProps.edit.record.bak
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

    this.props.form.validateFieldsAndScroll((err, values) => {
      if (err) {
        message.error(`表单错误，请核对！！！`, 2.5);
      } else {
        let isChanged = this.isChanged();
        // 什么也没修改，直接关闭编辑窗口
        if (!isChanged) {
          console.log('什么也没修改');
          this.props.form.resetFields();
          this.props.onUserEditChange({ visible: false, record: undefined });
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
        this.props.onUserEditChange({ visible: false });
      }
    });
  };

  onCancel = () => {
    this.props.onUserEditChange({ visible: false, record: undefined });
    this.props.form.resetFields();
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

  isUniqueOptionChanged = (key, value) => {
    let isChanged = true;
    switch (key) {
      case 'wno': {
        if (_.isEqual(value, this.state.record.wno)) {
          isChanged = false;
        }
        break;
      }
      case 'email': {
        if (_.isEqual(value, this.state.record.email)) {
          isChanged = false;
        }
        break;
      }
      case 'loginname': {
        if (value === this.state.record.loginname) {
          isChanged = false;
        }
        break;
      }
      default:
        break;
    }
    return isChanged;
  };

  checkUnique = (rule, value, callback) => {
    let isChanged = this.isUniqueOptionChanged(rule.field, value);
    if (!isChanged) {
      callback();
      return;
    }

    const tips = { 'wno': '工号', 'loginname': '登录名', 'email': '邮箱' };
    const promise = new Promise((resolve, reject) => {
      if (!value || value.trim().length === 0) {
        reject(new Error(`${tips[rule.field]}不能为空。`));
      }
      const queryKey = rule.field + 'Eq';
      getUserList({ data: { [queryKey]: value } },
        (ret) => {
          if (ret.totalCount > 0) {
            reject(new Error(`${value}已被占用`))
          } else {
            resolve()
          }
        }
      );
    });
    promise.then(
      suc => callback(),
      err => callback(err),
    );
  };

  render() {
    const { getFieldDecorator } = this.props.form;
    const { edit, org } = this.props.user;

    return (
      <Modal
        allowClear
        title={_.isNil(edit.record) ? '新建用户' : '编辑用户'}
        visible={ edit.visible }
        width={800}
        maskClosable={false}
        onOk={this.onOk}
        onCancel={this.onCancel}
      >
        <Alert message="注意" type="warning" showIcon
               description="选择 JDBC 认证方式必须在密码操作页面进行密码设置。"/>
        <br />
        <Form>
          <Row gutter={40}>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="登录名"
                hasFeedback
              >
                {getFieldDecorator('loginname', {
                  rules: [
                    { required: true, message: '请输入登录名' },
                    { validator: this.checkUnique }
                  ],
                  initialValue: _.isNil(edit.record) ? '' : edit.record.loginname
                })(
                  <Input onChange={ e => this.onChange('loginname', e.target.value)} />
                )}
              </FormItem>
            </Col>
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
          </Row>

          <Row gutter={40}>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="工号"
                hasFeedback
              >
                {getFieldDecorator('wno', {
                  rules: [
                    { required: true, message: '请输入您的工号' },
                    { validator: this.checkUnique }
                  ],
                  initialValue: _.isNil(edit.record) ? '' : edit.record.wno
                })(
                  <Input onChange={ e => this.onChange('wno', e.target.value)} />
                )}
              </FormItem>
            </Col>

            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="姓名"
                hasFeedback
              >
                {getFieldDecorator('name', {
                  initialValue: _.isNil(edit.record) ? '' : edit.record.name
                })(
                  <Input onChange={ e => this.onChange('name', e.target.value)} />
                )}
              </FormItem>
            </Col>

          </Row>

          <Row gutter={40}>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="分机号"
                hasFeedback
              >
                {getFieldDecorator('tel', {
                  initialValue: _.isNil(edit.record) ? '' : edit.record.tel
                })(
                  <Input onChange={ e => this.onChange('tel', e.target.value)} />
                )}
              </FormItem>
            </Col>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="邮箱"
                hasFeedback
              >
                {getFieldDecorator('email', {
                  rules: [
                    { type: 'email', message: '邮箱格式不正确' },
                    { required: true, message: '请输入您的邮箱' },
                    { validator: this.checkUnique }
                  ],
                  initialValue: _.isNil(edit.record) ? '' : edit.record.email
                })(
                  <Input onChange={ e => this.onChange('email', e.target.value)} />
                )}
              </FormItem>
            </Col>
          </Row>

          <Row gutter={40}>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="手机号"
                hasFeedback
              >
                {getFieldDecorator('mobile', {
                  initialValue: _.isNil(edit.record) ? '' : edit.record.mobile
                })(
                  <Input onChange={ e => this.onChange('mobile', e.target.value)} />
                )}
              </FormItem>
            </Col>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="部门"
              >
                {getFieldDecorator('organizeId', {
                  rules: [{
                    required: true, message: '请选择您的部门',
                  }],
                  initialValue: _.isNil(edit.record) ? undefined : _.toString(edit.record.organizeId)
                })(
                  <TreeSelect
                    dropdownStyle={{ maxHeight: 400, overflow: 'auto' }}
                    treeData={getTreeData(org.list)}
                    placeholder="请选择您的部门"
                    treeDefaultExpandAll
                    onChange={ value => this.onChange('organizeId', _.toString(value))}
                  />
                )}
              </FormItem>
            </Col>
          </Row>

          <Row gutter={40}>
            <Col span={12}>
              <FormItem
                {...formItemLayout}
                label="备注"
              >
                {getFieldDecorator('bak', {
                  initialValue: _.isNil(edit.record) ? '' : edit.record.bak
                })(
                  <TextArea
                    size="large"
                    autosize={{ minRows: 10, maxRows: 15 }}
                    onChange={ e => this.onChange('bak', e.target.value)}
                  />
                )}
              </FormItem>
            </Col>
          </Row>
        </Form>
      </Modal>
    );
  }
}
const WrappedUserEditModal = Form.create()(UserEditModal);
export default WrappedUserEditModal;
