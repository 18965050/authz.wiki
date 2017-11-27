import React from 'react';
import { Form, Row, Col, Input, Button, Icon, DatePicker, Select } from 'antd';
import moment from 'moment';
const { RangePicker } = DatePicker;
const FormItem = Form.Item;
const Option = Select.Option;
import {
  ROLE_TYPE_PRESET,
  ROLE_TYPE_NEWSET,
  ROLE_STATUS_ENABLE,
  ROLE_STATUS_DISABLE
} from './redux/constants';


import './RoleListSearch.css'

const formItemLayout = {
  labelCol: { span: 6 },
  wrapperCol: { span: 12 },
};

class RoleListSearch extends React.Component {
  state = {
    expand: false,
  };

  shouldComponentUpdate(nextProps, nextState) {
    return this.props.search !== nextProps.search || this.state !== nextState;
  }

  componentWillMount() {
    this.props.onRoleSearchChange({ reset: true });
  }

  toggle = () => {
    const { expand } = this.state;
    this.setState({ expand: !expand });
  }

  onKeyDown = (e) => {
    if (e.key === 'Enter') {
      this.handleSearch();
    }
  };

  onChange = (k, v) => {
    this.props.onRoleSearchChange({[k]: v});
  }

  handleSearch = () => {
    this.props.onRoleSearchSubmit(this.props.search);
  }

  handleReset = () => {
    // 这里只重置了搜索区内容，分页及排序没有重置
    this.props.onRoleSearchChange({
      roleIdEq: '',
      nameLike: '',
      keyEq: '',
      typeEq: '',
      statusEq: '',
      modifyTimeGt: '',
      modifyTimeLt: ''
    });
  }

  render() {
    const { search } = this.props;
    return (
      <div className="role-search-form" onKeyDown={this.onKeyDown}>
        <Row>
          <Col span={8} key='id'>
            <FormItem {...formItemLayout} label={`ID`}>
              <Input placeholder="请输入" style={{ width: 260 }} value={search.roleIdEq} onChange={ e => this.onChange('roleIdEq', e.target.value)} />
            </FormItem>
          </Col>
          <Col span={8} key='name'>
            <FormItem {...formItemLayout} label={`名称`}>
              <Input placeholder="请输入" style={{ width: 260 }} value={search.nameLike} onChange={ e => this.onChange('nameLike', e.target.value)} />
            </FormItem>
          </Col>
          <Col span={8} key='key'>
            <FormItem {...formItemLayout} label={`KEY`}>
              <Input placeholder="请输入" style={{ width: 260 }} value={search.keyEq} onChange={ e => this.onChange('keyEq', e.target.value)} />
            </FormItem>
          </Col>
        </Row>
        <Row style={{ display: this.state.expand ? 'none' : '' }}>
          <Col span={8} key='type'>
            <FormItem {...formItemLayout} label={`类型`}>
              <Select style={{ width: 260 }} value={search.typeEq || ''} onChange={ value => this.onChange('typeEq', value)}>
                <Option value="">全部</Option>
                <Option value={`${ROLE_TYPE_PRESET}`}>内置</Option>
                <Option value={`${ROLE_TYPE_NEWSET}`}>自建</Option>
              </Select>
            </FormItem>
          </Col>
          <Col span={8} key='status'>
            <FormItem {...formItemLayout} label={`状态`}>
              <Select style={{ width: 260 }} value={search.statusEq || ''} onChange={ value => this.onChange('statusEq', value)} >
                <Option value="">全部</Option>
                <Option value={`${ROLE_STATUS_ENABLE}`}>启用</Option>
                <Option value={`${ROLE_STATUS_DISABLE}`}>停用</Option>
              </Select>
            </FormItem>
          </Col>
          <Col span={8} key='modifyTime'>
            <FormItem {...formItemLayout} label={`修改时间`}>
              <RangePicker
                showTime={{ format: 'HH:mm' }}
                format="YYYY-MM-DD HH:mm"
                placeholder={['起始时间', '结束时间']}
                style={{ width: 260 }}
                value={search.modifyTimeGt && search.modifyTimeLt ? [
                    moment(search.modifyTimeGt, 'YYYY-MM-DD HH:mm'),
                    moment(search.modifyTimeLt, 'YYYY-MM-DD HH:mm'),
                  ] : []}
                onChange={ (dates, dateStrings) => {
                  this.onChange('modifyTimeGt', `${dateStrings[0]}:00`);
                  this.onChange('modifyTimeLt', `${dateStrings[1]}:00`);
              }}
              />
            </FormItem>
          </Col>
        </Row>
        <Row type="flex" justify="end">
          <Col span={6} offset={16}>
            <Button type="primary" htmlType="submit" onClick={this.handleSearch}>搜索</Button>
            <Button style={{ marginLeft: 8 }} onClick={this.handleReset}>
              重置
            </Button>
            <a style={{ marginLeft: 8, fontSize: 12 }} onClick={this.toggle}>
              {this.state.expand ? '展开' : '收起'} <Icon type={this.state.expand ? 'down' : 'up'} />
            </a>
          </Col>
        </Row>
      </div>
    );
  }
}

export default RoleListSearch;
