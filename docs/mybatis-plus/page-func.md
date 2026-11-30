# Page 和 IPage

Page 是 IPage 的实现类，能不能用 Page 接收，取决于方法返回的是不是泛型或具体类型。

## IService.page(...) 是泛型方法

```java
default <E extends IPage<T>> E page(E page) {}
```

返回值类型跟着你传进去的实参走。 传 Page, 返回就是 Page:

```java
Page<SystemPost> page = new Page<>(1, 10);
Page<SystemPost> result = systemPostService.page(page); // OK
IPage<SystemPost> info = systemPostService.page(page); // 也 OK, 向上转型
```

所以 Page, IPage 两种写法都能编译，你看到 `IPage<SystemPost> list = systemPostService.page(page)`; 只是
**变量声明了接口**，不是必须

## 自定义 Mapper 方法写死了 IPage

```java
//ApartmentInfoMapper
// 返回类型就是 IPage,没有泛型
IPage<ApartmentItemVo> pageApartmentItemVo(IPage<ApartmentItemVo> page, ApartmentQueryVo queryVo);
```

```java
IPage<ApartmentItemVo> r = mapper.pageApartmentItemVo(page, q); // OK
Page<ApartmentItemVo> r2 = mapper.pageApartmentItemVo(page, q); // 编译不过
Page<ApartmentItemVo> r3 = (Page<ApartmentItemVo>) mapper.pageApartmentItemVo(page, q); // 强制转换
```

## 实用技巧

MyBatis-Plus 的分页拦截器是把结果**写回你传入的哪个Page对象**，所以即使方法返回 IPage, 你也可以直接使用传入的 page:

```java
Page<ApartmentItemVo> page = new Page<>(1, 10);
mapper.pageApartmentItemVo(page, queryVo);
List<ApartmentItemVo> records = page.getRecords();
long total = page.getTotal();
```