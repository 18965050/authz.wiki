package cn.xyz.medusa.springel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.common.TemplateParserContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import cn.xyz.medusa.authc.UserMenuRelateService;

/**
 * <pre>
 * </pre>
 *
 * @author lvchenggang
 * @date 2017年8月22日 上午10:25:23
 * 
 */

public class SpelGrammar {

    public static void main(String[] args) {
        // testLiteralExpression();
        // testArray();
        // testCollection();
        // testVisitColl();
        // testFuncCall();
        // terOperator();
        testCustomT();
        // testConstructorCall();
        // testSafeNav();
        // testCollectionChoice();
        // testCollectionShadow();
        // testTemplate();
    }

    public static void testLiteralExpression() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // 使用直接量表达式
        Expression exp = parser.parseExpression("\"VipMao\"");
        System.out.println(exp.getValue(String.class));
        exp = parser.parseExpression("6.9");
        System.out.println(exp.getValue(Double.class));
        exp = parser.parseExpression("3*(2+1)");
        System.out.println(exp.getValue(Integer.class));
        exp = parser.parseExpression("true && true");
        System.out.println(exp.getValue(Boolean.class));
    }

    public static void testArray() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // ------------使用SpEL创建数组-----------
        Expression exp = parser.parseExpression("new String[]{'Struts2','Hibernate','Spring'}");
        System.out.println(exp.getValue(String.class));
        // 创建二维数组
        exp = parser.parseExpression("new int[2][4]");
        System.out.println(exp.getValue(int.class));
    }

    public static void testCollection() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // ------------使用SpEL创建数组-----------
        Expression exp = parser.parseExpression("{'java','c语言','PHP'}");
        System.out.println(exp.getValue(String.class));
        // 创建“二维”List集合
        exp = parser.parseExpression("{{'孙悟空' , '哪吒'}, {'刘备' , '诸葛亮'}}");
        System.out.println(exp.getValue());
    }

    public static void testVisitColl() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // ------------使用SpEL创建数组-----------
        // ------------使用SpEL访问List集合、Map集合的元素-----------
        List<String> list = new ArrayList<String>();
        list.add("java");
        list.add("PHP");
        Map<String, Double> map = new HashMap<String, Double>();
        map.put("math", 78.8);
        map.put("chinese", 98.6);
        map.put("english", 92.2);
        // 创建一个EvaluationContext对象，作为SpEL解析变量的上下文
        EvaluationContext ctx = new StandardEvaluationContext();
        // 设置两个变量
        ctx.setVariable("list", list);
        ctx.setVariable("myMap", map);
        // 修改并访问集合
        parser.parseExpression("#list[0]").setValue(ctx, "JavaEE");
        parser.parseExpression("#myMap['math']").setValue(ctx, 99.9);
        System.out.println("List集合中第一个元素为：" + parser.parseExpression("#list[0]").getValue(ctx));
        System.out.println("map中修改后的value为：" + parser.parseExpression("#myMap['math']").getValue(ctx));
    }

    public static void testFuncCall() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // ------------使用SpEL调用方法-----------
        // 调用String对象的substring()方法
        System.out.println(parser.parseExpression("'VipMao'.substring(0,3)").getValue());
        List<String> list = new ArrayList<String>();
        list.add("java");
        list.add("PHP");
        // 创建一个EvaluationContext对象，作为SpEL解析变量的上下文
        EvaluationContext ctx = new StandardEvaluationContext();
        // 设置两个变量
        ctx.setVariable("list", list);
        System.out.println(parser.parseExpression("#list.subList(0,2)").getValue(ctx));
    }

    public static void terOperator() {
        // ------------在SpEL中使用运算符-----------
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        List<String> list = new ArrayList<String>();
        list.add("java");
        list.add("PHP");
        // 创建一个EvaluationContext对象，作为SpEL解析变量的上下文
        EvaluationContext ctx = new StandardEvaluationContext();
        // 设置两个变量
        ctx.setVariable("list", list);
        parser.parseExpression("#list[0]='JavaEE'").getValue(ctx);
        System.out.println(parser.parseExpression("#list").getValue(ctx));
        // 使用三元运算符
        System.out.println(parser.parseExpression("#list.size()>3?'mylist长度大于3':'mylist长度不大于3'").getValue(ctx));
    }

    public static void testCustomT() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // ------------在SpEL中使用类型运算符-----------
        // 调用Math的静态方法
        System.out.println(parser.parseExpression("T(java.lang.Math).random()").getValue());
        // 调用Math的静态方法
        System.out.println(parser.parseExpression("T(System).getProperty('os.name')").getValue());
        EvaluationContext ctx = new StandardEvaluationContext();
        Person person = new Person(1, "lcg", 70);
        ctx.setVariable("person", person);
        parser.parseExpression("T(System).out.println(#person.customToString('aa'))").getValue(ctx);
        UserMenuRelateService userMenuRelateService = new UserMenuRelateService();
        ctx.setVariable("userMenuRelateService", userMenuRelateService);
        Set<String> permExprSet = new HashSet<>();
        // permExprSet.add("TEST:ADD");
        // permExprSet.add("TEST:MOD");
        ctx.setVariable("permExprSet", permExprSet);
        Object obj = parser.parseExpression("#userMenuRelateService.menuPermCheck(#permExprSet,'TEST:*')")
                .getValue(ctx);
        System.out.println(obj);
    }

    public static void testConstructorCall() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // ------------在SpEL中调用构造器-----------
        System.out.println(parser.parseExpression("new String('HelloWorld').substring(2, 4)").getValue());
        // System.out.println(parser.parseExpression("new javax.swing.JFrame('测试').setVisible('true')").getValue());
    }

    public static void testSafeNav() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // ------------在SpEL中使用安全导航操作-----------
        // 使用安全操作，将输出null
        System.out.println("---" + parser.parseExpression("#foo?.bar").getValue());
        // 不使用安全操作，将引发NullPointerException异常
        // System.out.println(parser.parseExpression("#foo.bar").getValue());
    }

    public static void testCollectionChoice() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        List<String> list = new ArrayList<String>();
        list.add("java");
        list.add("PHP");
        list.add("JavaScript");
        Map<String, Double> map = new HashMap<String, Double>();
        map.put("math", 92.8);
        map.put("chinese", 98.6);
        map.put("english", 92.2);
        // 创建一个EvaluationContext对象，作为SpEL解析变量的上下文
        EvaluationContext ctx = new StandardEvaluationContext();
        // 设置两个变量
        ctx.setVariable("list", list);
        ctx.setVariable("myMap", map);
        // 长度大于7的list集合元素将被筛选出来
        Expression expr = parser.parseExpression("#list.?[length()>7]");
        System.out.println("符合条件的List元素是：" + expr.getValue(ctx));
        // key的长度小于5且value>90的map元素将被筛选出来
        expr = parser.parseExpression("#myMap.?[key.length()<5&&value>90]");
        System.out.println("符合条件的Map值为:" + expr.getValue(ctx));
    }

    public static void testCollectionShadow() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        List<String> list = new ArrayList<String>();
        list.add("java");
        list.add("PHP");
        list.add("JavaScript");
        // 创建一个EvaluationContext对象，作为SpEL解析变量的上下文
        EvaluationContext ctx = new StandardEvaluationContext();
        // 设置变量
        ctx.setVariable("list", list);
        // ------------在SpEL中对集合进行投影-----------
        // 将每个集合元素进行截取，组成新的集合
        Expression expr = parser.parseExpression("#list.![substring(1,3)]");
        System.out.println("投影后的新集合为：" + expr.getValue(ctx));
        List<Person> list2 = new ArrayList<Person>();
        list2.add(new Person(1, "VipMao", 130));
        list2.add(new Person(2, "ZhuLin", 105));
        ctx.setVariable("mylist2", list2);
        expr = parser.parseExpression("#mylist2");
        System.out.println("投影前的集合为：" + expr.getValue(ctx));
        // 投影条件是 只要name属性
        expr = parser.parseExpression("#mylist2.![name]");
        System.out.println("投影后的新集合为" + expr.getValue(ctx));
    }

    public static void testTemplate() {
        // 创建一个ExpressionParser对象，用于解析表达式
        ExpressionParser parser = new SpelExpressionParser();
        // ------------在SpEL中使用表达式模板-----------
        Person p1 = new Person(1, "孙悟空", 120);
        Person p2 = new Person(2, "猪八戒", 220);
        Expression expr3 = parser.parseExpression("我的名字是#{name}" + ",体重是#{weight}", new TemplateParserContext());
        // 将使用p1对象name、height填充上面表达式模板中的#{}
        System.out.println(expr3.getValue(p1));
        // 将使用p2对象name、height填充上面表达式模板中的#{}
        System.out.println(expr3.getValue(p2));
    }

}

class Person {
    public Integer id;
    // 注意: 必须是public,否则mylist2.![name]访问不到
    public String name;
    public int weight;

    public Person(Integer id, String name, int weight) {
        this.id = id;
        this.name = name;
        this.weight = weight;
    }
    // 省略所有set、get方法

    public String toString() {
        return "id:" + id + ",name:" + name + ",weight:" + weight;
    }

    public String customToString(String arg) {
        return "hello" + arg;
    }

}
