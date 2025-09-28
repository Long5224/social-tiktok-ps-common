## Service Module Structure

Cấu trúc package của 1 module service:

```sh
.
├── interfaces/
│   ├── rest #optional
│   ├── graphql #optional
│   └── grpc #optional
├── application/
│   ├── model
│   ├── service
│   ├── helper #optional
│   └── ...
├── domain/
│   ├── product/
│   │   ├── model
│   │   ├── repository
│   │   ├── rule #optional
│   │   └── event #optional
│   ├── collection/
│   │   └── ...
│   └── ...
└── infrastructure
```

Trong đó:

- `interfaces`: Chứa các thành phần để bên ngoài tương tác với service. Thường đặt các RestController, Grpc Interface
- `application`: Chứa các use case sử dụng service, thường sau đó forward tới tầng domain. Ví dụ có thể implement các use case của tầng `interfaces`, xử lý các event, side effect, ...
- `domain`: Chứa các model (entity) và repository. Với các domain thiết kế theo DDD thì có thể có thêm một số thư mục khác như rule, event
- `infrastructure`: Chứa các đối tượng tương tác tới các infra như db, kafka, rabbitmq, ... Ví dụ các cấu hình runtime của service, implement các Repository

Tài liệu tham khảo:

- https://learn.microsoft.com/en-us/dotnet/architecture/microservices/microservice-ddd-cqrs-patterns/ddd-oriented-microservice
- https://aspnetboilerplate.com/Pages/Documents/NLayer-Architecture

## Service Scope/Design

### Scope

Phạm vi nhiệm vụ của một service bao gồm một phần hoặc toàn bộ các mục sau:

- Interface (Restapi, graphqlApi, ..) để bên ngoài (các service khác, 3rd party ...) sử dụng
- Các job xử lý các tác vụ bất đồng bộ hoặc xử lý tương tác với interface của các service khác.

Ví dụ: Nhiệm vụ của Product service bao gồm:

- cung cấp api product, api variant để xử lý nghiệp vụ phần sản phẩm
- job xử lý index dữ liệu lên Elasticsearch để phục vụ dữ liệu cho api tìm kiếm sản phẩm
- job xử lý gọi sang interface của phần kho để khởi tạo kho khi tạo sản phẩm / variant
- ...

**Chú ý**:
Phạm vi nhiệm vụ của một service trong hầu hết các trường hợp sẽ làm theo quy tắc trên.
Tuy nhiên nếu gặp trường hợp cần tách riêng một phần job hay interface ra service khác thì cần trao đổi với maintainer & hội đồng maintainer để được đánh giá.

### Design

- Các service cung cấp api hoặc nghiệp vụ đơn giản nên sử dụng thiết kế CRUD:
    - tạo entity trong thư mục `domain/model`
    - xử lý logic trong thư mục `application/service`

- Các service có nghiệp vụ phức tạp nên sử dụng thiết kế theo Domain Driven Design (DDD). Việc implement DDD nên sử dụng ORM để giảm thời gian code và lượng model cần phải tạo.

Tài liệu tham khảo thiết kế và implement DDD:

Example Repository:

- https://github.com/joolu/ddd-sample.git
- https://github.com/dotnet-architecture/eShopOnContainers.git
- https://github.com/kgrzybek/modular-monolith-with-ddd.git

Blog

- https://dev.to/peholmst/tactical-domain-driven-design-17dp
- https://learn.microsoft.com/en-us/dotnet/architecture/microservices/microservice-ddd-cqrs-patterns/microservice-domain-model
- https://enterprisecraftsmanship.com/posts/having-the-domain-model-separate-from-the-persistence-model/
- https://khorikov.org/posts/2020-04-20-when-do-you-need-persistence-model/
- https://www.mehdi-khalili.com/orm-anti-patterns-part-4-persistence-domain-model
- https://enterprisecraftsmanship.com/posts/domain-model-purity-lazy-loading/
- https://enterprisecraftsmanship.com/posts/domain-model-purity-completeness/
- https://www.dddcommunity.org/library/vernon_2011/

Youtube Channel

- https://www.youtube.com/@ddd_eu/videos

Book

- Domain-Driven Design (Eric Evan)
- Implementing Domain-Driven Design (Vaugh Vernon)
- Patterns, Principles, Practices of Domain-Driven Design (Scott Millett with Nick Tune)
- Learning Domain-Driven Design: Aligning Software Architecture and Business Strategy (Vlad Khononov)
