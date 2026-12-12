import type {Metadata} from "next";
import ProductSearch from "./product-search";
export const metadata:Metadata={title:"Product search — PricePulse",description:"Search GreenLeaf products with sales history and competitor market data."};
export default function ProductsPage(){return <ProductSearch/>}
